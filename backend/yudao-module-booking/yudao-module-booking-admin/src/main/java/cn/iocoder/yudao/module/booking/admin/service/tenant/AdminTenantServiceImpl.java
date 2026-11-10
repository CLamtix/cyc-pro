package cn.iocoder.yudao.module.booking.admin.service.tenant;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantTenantOpenRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantTenantRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.merchant.vo.MerchantTenantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsMerchantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsTenantPageReqVO;
import cn.iocoder.yudao.module.booking.admin.controller.ops.vo.OpsTenantRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.shop.vo.ShopOpenRespVO;
import cn.iocoder.yudao.module.booking.admin.controller.shop.vo.ShopUpdateReqVO;
import cn.iocoder.yudao.module.booking.admin.service.shop.AdminShopService;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.merchant.MerchantMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.shop.ShopMapper;
import cn.iocoder.yudao.module.booking.enums.BookingStatusEnum;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.shop.ShopService;
import cn.iocoder.yudao.module.booking.util.BookingFileHelper;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import cn.iocoder.yudao.module.system.enums.tenant.TenantTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.MERCHANT_SYSTEM_TENANT_NOT_ALLOWED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SHOP_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_OPEN;

/**
 * 管理端企业资料、开业歇业与运营巡检实现
 */
@Service
@Validated
@Slf4j
public class AdminTenantServiceImpl implements AdminTenantService {

    private static final String MINI_PROGRAM_PATH_PREFIX = "pages/shop/home?code=";

    @Resource
    private TenantMapper tenantMapper;
    @Resource
    private MerchantMapper merchantMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private MerchantService merchantService;
    @Resource
    private ShopService shopService;
    @Resource
    private AdminShopService adminShopService;
    @Resource
    private BookingFileHelper bookingFileHelper;

    @Override
    public MerchantTenantRespVO getProfile() {
        TenantDO tenant = getRequiredCurrentTenant();
        assertNormalTenant(tenant);
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenant.getId());
        ShopDO shop = requireDefaultShop(merchant);
        return toMerchantResp(tenant, merchant, shop);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(MerchantTenantUpdateProfileReqVO reqVO) {
        TenantDO tenant = getRequiredCurrentTenant();
        assertNormalTenant(tenant);
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenant.getId());
        ShopDO shop = requireDefaultShop(merchant);
        applyMerchantCore(merchant, reqVO.getShortName(), reqVO.getLogoUrl(), reqVO.getCategory(),
                reqVO.getWxMchId());
        applyShopProfile(shop, reqVO.getAddress(), reqVO.getLatitude(), reqVO.getLongitude(),
                reqVO.getConfigJson(), reqVO.getLogoUrl());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MerchantTenantOpenRespVO open() {
        TenantDO tenant = getRequiredCurrentTenant();
        assertNormalTenant(tenant);
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenant.getId());
        ShopDO shop = requireDefaultShop(merchant);
        ShopOpenRespVO opened = adminShopService.openShop(shop.getId());
        MerchantTenantOpenRespVO respVO = new MerchantTenantOpenRespVO();
        respVO.setTenantCode(opened.getShopCode());
        respVO.setMiniProgramPath(opened.getMiniProgramPath());
        respVO.setOpenedAt(opened.getOpenedAt());
        return respVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close() {
        TenantDO tenant = getRequiredCurrentTenant();
        assertNormalTenant(tenant);
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenant.getId());
        ShopDO shop = requireDefaultShop(merchant);
        adminShopService.closeShop(shop.getId());
    }

    @Override
    public PageResult<OpsTenantRespVO> getOpsBookingPage(OpsTenantPageReqVO reqVO) {
        Map<Long, TenantDO> tenantMap;
        if (StrUtil.isNotBlank(reqVO.getName())) {
            List<TenantDO> tenants = TenantUtils.executeIgnore(() -> tenantMapper.selectList(
                    new LambdaQueryWrapperX<TenantDO>()
                            .like(TenantDO::getName, reqVO.getName())
                            .ne(TenantDO::getTenantType, TenantTypeEnum.SYSTEM.getType())));
            if (CollUtil.isEmpty(tenants)) {
                return PageResult.empty();
            }
            tenantMap = tenants.stream().collect(Collectors.toMap(TenantDO::getId, Function.identity()));
        } else {
            tenantMap = null;
        }

        PageResult<MerchantDO> page = TenantUtils.executeIgnore(() -> {
            LambdaQueryWrapperX<MerchantDO> wrapper =
                    new LambdaQueryWrapperX<MerchantDO>()
                            .likeIfPresent(MerchantDO::getTenantCode, reqVO.getTenantCode())
                            .eqIfPresent(MerchantDO::getStatus, reqVO.getBookingStatus())
                            .orderByDesc(MerchantDO::getId);
            if (tenantMap != null) {
                wrapper.in(MerchantDO::getTenantId, tenantMap.keySet());
            }
            return merchantMapper.selectPage(reqVO, wrapper);
        });

        List<OpsTenantRespVO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(page.getList())) {
            Set<Long> tenantIds = page.getList().stream().map(MerchantDO::getTenantId).collect(Collectors.toSet());
            Map<Long, TenantDO> map = loadTenantMap(tenantIds);
            for (MerchantDO merchant : page.getList()) {
                TenantDO tenant = map.get(merchant.getTenantId());
                if (tenant != null && isSystemTenant(tenant)) {
                    continue;
                }
                ShopDO shop = shopService.getFirstByMerchantId(merchant.getId());
                OpsTenantRespVO item = new OpsTenantRespVO();
                item.setId(merchant.getTenantId());
                if (tenant != null) {
                    item.setName(tenant.getName());
                    item.setContactName(tenant.getContactName());
                    item.setContactMobile(tenant.getContactMobile());
                    item.setStatus(tenant.getStatus());
                }
                String entryCode = shop != null && StrUtil.isNotBlank(shop.getShopCode())
                        ? shop.getShopCode() : merchant.getTenantCode();
                item.setTenantCode(entryCode);
                item.setBookingStatus(shop != null ? shop.getBookingStatus() : merchant.getStatus());
                item.setOpenedAt(shop != null ? shop.getOpenedAt() : merchant.getOpenedAt());
                item.setCategory(merchant.getCategory());
                item.setAddress(shop != null ? shop.getAddress() : merchant.getAddress());
                fillMiniProgramPath(item, entryCode);
                list.add(item);
            }
        }
        return new PageResult<>(list, page.getTotal());
    }

    @Override
    public MerchantTenantRespVO getOpsProfile(Long tenantId) {
        TenantDO tenant = requireNormalTenant(tenantId);
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenantId);
        ShopDO shop = requireDefaultShop(merchant);
        return toMerchantResp(tenant, merchant, shop);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOpsProfile(OpsMerchantUpdateProfileReqVO reqVO) {
        TenantDO tenant = requireNormalTenant(reqVO.getTenantId());
        MerchantDO merchant = merchantService.getRequiredByTenantId(tenant.getId());
        ShopDO shop = requireDefaultShop(merchant);
        applyMerchantCore(merchant, reqVO.getShortName(), reqVO.getLogoUrl(), reqVO.getCategory(),
                reqVO.getWxMchId());
        applyShopProfile(shop, reqVO.getAddress(), reqVO.getLatitude(), reqVO.getLongitude(),
                reqVO.getConfigJson(), reqVO.getLogoUrl());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forceClose(Long tenantId) {
        requireNormalTenant(tenantId);
        List<MerchantDO> merchants = TenantUtils.executeIgnore(
                () -> merchantMapper.selectListByTenantId(tenantId));
        if (CollUtil.isEmpty(merchants)) {
            throw exception(TENANT_NOT_EXISTS);
        }
        boolean closedAny = false;
        for (MerchantDO merchant : merchants) {
            List<ShopDO> shops = TenantUtils.executeIgnore(
                    () -> shopMapper.selectListByMerchantId(merchant.getId()));
            if (CollUtil.isEmpty(shops)) {
                continue;
            }
            for (ShopDO shop : shops) {
                if (!BookingStatusEnum.OPEN.getStatus().equals(shop.getBookingStatus())) {
                    continue;
                }
                adminShopService.forceCloseShop(shop.getId());
                closedAny = true;
            }
        }
        if (!closedAny) {
            throw exception(TENANT_NOT_OPEN);
        }
        log.info("[forceClose][tenantId={}] 运营强制歇业全部开业店铺", tenantId);
    }

    private ShopDO requireDefaultShop(MerchantDO merchant) {
        ShopDO shop = shopService.getFirstByMerchantId(merchant.getId());
        if (shop == null) {
            throw exception(SHOP_NOT_EXISTS);
        }
        return shop;
    }

    private void applyMerchantCore(MerchantDO merchant, String shortName, String logoUrl, String category,
                                   String wxMchId) {
        String promotedLogo = bookingFileHelper.promoteUrl(logoUrl, merchant.getTenantId(),
                StrUtil.blankToDefault(merchant.getMerchantCode(), merchant.getTenantCode()));
        MerchantDO update = new MerchantDO();
        update.setId(merchant.getId());
        update.setShortName(shortName);
        update.setLogoUrl(promotedLogo);
        update.setCategory(category);
        update.setWxMchId(wxMchId);
        TenantUtils.executeIgnore(() -> merchantMapper.updateById(update));
    }

    private void applyShopProfile(ShopDO shop, String address, BigDecimal latitude,
                                  BigDecimal longitude, String configJson, String logoUrl) {
        ShopUpdateReqVO updateReqVO = new ShopUpdateReqVO();
        updateReqVO.setId(shop.getId());
        updateReqVO.setName(shop.getName());
        updateReqVO.setLogoUrl(StrUtil.blankToDefault(logoUrl, shop.getLogoUrl()));
        updateReqVO.setAddress(address);
        updateReqVO.setLatitude(latitude);
        updateReqVO.setLongitude(longitude);
        updateReqVO.setConfigJson(configJson);
        TenantUtils.execute(shop.getTenantId(), () -> {
            adminShopService.updateShop(updateReqVO);
            return null;
        });
    }

    private MerchantTenantRespVO toMerchantResp(TenantDO tenant, MerchantDO merchant, ShopDO shop) {
        MerchantTenantRespVO respVO = new MerchantTenantRespVO();
        respVO.setId(tenant.getId());
        respVO.setName(tenant.getName());
        respVO.setContactName(tenant.getContactName());
        respVO.setContactMobile(tenant.getContactMobile());
        respVO.setShortName(merchant.getShortName());
        respVO.setLogoUrl(StrUtil.blankToDefault(shop.getLogoUrl(), merchant.getLogoUrl()));
        respVO.setCategory(merchant.getCategory());
        respVO.setWxMchId(merchant.getWxMchId());
        respVO.setAddress(shop.getAddress());
        respVO.setLatitude(shop.getLatitude());
        respVO.setLongitude(shop.getLongitude());
        respVO.setConfigJson(shop.getConfigJson());
        respVO.setBookingStatus(shop.getBookingStatus());
        respVO.setOpenedAt(shop.getOpenedAt());
        String code = StrUtil.blankToDefault(shop.getShopCode(), merchant.getTenantCode());
        respVO.setTenantCode(code);
        fillMiniProgramPath(respVO, code);
        return respVO;
    }

    private TenantDO getRequiredCurrentTenant() {
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        TenantDO tenant = tenantMapper.selectById(tenantId);
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        return tenant;
    }

    private TenantDO requireNormalTenant(Long tenantId) {
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(tenantId));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        assertNormalTenant(tenant);
        return tenant;
    }

    private void assertNormalTenant(TenantDO tenant) {
        if (isSystemTenant(tenant)) {
            throw exception(MERCHANT_SYSTEM_TENANT_NOT_ALLOWED);
        }
    }

    private boolean isSystemTenant(TenantDO tenant) {
        if (tenant == null) {
            return false;
        }
        if (tenant.getTenantType() != null) {
            return Objects.equals(tenant.getTenantType(), TenantTypeEnum.SYSTEM.getType());
        }
        return Objects.equals(tenant.getPackageId(), TenantDO.PACKAGE_ID_SYSTEM);
    }

    private void fillMiniProgramPath(MerchantTenantRespVO target, String tenantCode) {
        if (target != null && StrUtil.isNotBlank(tenantCode)) {
            target.setMiniProgramPath(MINI_PROGRAM_PATH_PREFIX + tenantCode);
        }
    }

    private void fillMiniProgramPath(OpsTenantRespVO target, String tenantCode) {
        if (target != null && StrUtil.isNotBlank(tenantCode)) {
            target.setMiniProgramPath(MINI_PROGRAM_PATH_PREFIX + tenantCode);
        }
    }

    private Map<Long, TenantDO> loadTenantMap(Collection<Long> tenantIds) {
        if (CollUtil.isEmpty(tenantIds)) {
            return Collections.emptyMap();
        }
        List<TenantDO> tenants = TenantUtils.executeIgnore(() -> tenantMapper.selectList(TenantDO::getId, tenantIds));
        if (CollUtil.isEmpty(tenants)) {
            return Collections.emptyMap();
        }
        return tenants.stream().collect(Collectors.toMap(TenantDO::getId, Function.identity()));
    }

}
