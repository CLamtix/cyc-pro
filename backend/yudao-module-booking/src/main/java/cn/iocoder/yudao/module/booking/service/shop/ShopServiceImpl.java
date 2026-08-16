package cn.iocoder.yudao.module.booking.service.shop;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsShopPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsShopRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.shop.vo.*;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.merchant.MerchantMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.shop.ShopMapper;
import cn.iocoder.yudao.module.booking.enums.BookingStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomStatusEnum;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScope;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScopeService;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.util.BookingCodeGenerator;
import cn.iocoder.yudao.module.booking.util.BookingFileHelper;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import cn.iocoder.yudao.module.system.enums.tenant.TenantTypeEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.*;

/**
 * 店铺 Service 实现
 */
@Service
@Validated
@Slf4j
public class ShopServiceImpl implements ShopService {

    private static final String MINI_PROGRAM_PATH_PREFIX = "pages/tenant/home?code=";

    @Resource
    private ShopMapper shopMapper;
    @Resource
    private MerchantMapper merchantMapper;
    @Resource
    private RoomMapper roomMapper;
    @Resource
    private TenantMapper tenantMapper;
    @Resource
    private BookingCodeGenerator bookingCodeGenerator;
    @Resource
    private BookingFileHelper bookingFileHelper;
    @Resource
    @Lazy
    private MerchantService merchantService;
    @Resource
    private StaffScopeService staffScopeService;

    @Override
    public String generateShopCode() {
        return bookingCodeGenerator.nextShopCode();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createShop(ShopCreateReqVO reqVO) {
        MerchantDO merchant = requireMerchantInCurrentTenant(reqVO.getMerchantId());
        staffScopeService.assertMerchantAccessible(merchant.getId());
        // 店长不可建店
        if (staffScopeService.getCurrent().getLevel() == StaffScope.Level.SHOP) {
            throw exception(STAFF_SCOPE_DENIED);
        }
        assertMerchantNotCancelled(merchant);
        String shopCode = generateShopCode();
        String storageCode = StrUtil.blankToDefault(merchant.getMerchantCode(), shopCode);
        String logoUrl = bookingFileHelper.promoteUrl(reqVO.getLogoUrl(), merchant.getTenantId(), storageCode);
        String configJson = bookingFileHelper.promoteConfigJson(reqVO.getConfigJson(), merchant.getTenantId(),
                storageCode);
        ShopDO shop = ShopDO.builder()
                .merchantId(merchant.getId())
                .shopCode(shopCode)
                .name(StrUtil.blankToDefault(reqVO.getName(),
                        StrUtil.blankToDefault(merchant.getShortName(), "未命名店")))
                .logoUrl(logoUrl)
                .address(reqVO.getAddress())
                .latitude(reqVO.getLatitude())
                .longitude(reqVO.getLongitude())
                .configJson(configJson)
                .bookingStatus(BookingStatusEnum.DRAFT.getStatus())
                .build();
        shop.setTenantId(merchant.getTenantId());
        shopMapper.insert(shop);
        log.info("[createShop][merchantId={} shopId={} code={}]", merchant.getId(), shop.getId(), shopCode);
        return shop.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateShop(ShopUpdateReqVO reqVO) {
        ShopDO shop = getRequiredInCurrentTenant(reqVO.getId());
        staffScopeService.assertShopAccessible(shop.getMerchantId(), shop.getId());
        assertShopNotCancelled(shop);
        MerchantDO merchant = merchantService.getRequired(shop.getMerchantId());
        String storageCode = StrUtil.blankToDefault(shop.getShopCode(),
                StrUtil.blankToDefault(merchant.getMerchantCode(), "t" + shop.getTenantId()));
        String logoUrl = bookingFileHelper.promoteUrl(reqVO.getLogoUrl(), shop.getTenantId(), storageCode);
        String configJson = bookingFileHelper.promoteConfigJson(reqVO.getConfigJson(), shop.getTenantId(),
                storageCode);
        ShopDO update = new ShopDO();
        update.setId(shop.getId());
        update.setName(reqVO.getName());
        update.setLogoUrl(logoUrl);
        update.setAddress(reqVO.getAddress());
        update.setLatitude(reqVO.getLatitude());
        update.setLongitude(reqVO.getLongitude());
        update.setConfigJson(configJson);
        shopMapper.updateById(update);
    }

    @Override
    public ShopRespVO getShop(Long id) {
        ShopDO shop = getRequiredInCurrentTenant(id);
        staffScopeService.assertShopAccessible(shop.getMerchantId(), shop.getId());
        return toResp(shop);
    }

    @Override
    public PageResult<ShopRespVO> getShopPage(ShopPageReqVO reqVO) {
        Long[] filter = staffScopeService.applyFilter(reqVO.getMerchantId(), null);
        Long merchantId = filter[0];
        requireMerchantInCurrentTenant(merchantId);
        StaffScope scope = staffScopeService.getCurrent();
        if (scope.getLevel() == StaffScope.Level.SHOP) {
            ShopDO shop = getRequiredInCurrentTenant(scope.getShopId());
            ShopRespVO resp = toResp(shop);
            fillMiniProgramPath(resp);
            return new PageResult<>(Collections.singletonList(resp), 1L);
        }
        PageResult<ShopDO> page = shopMapper.selectPageByMerchant(merchantId, reqVO.getName(),
                reqVO.getBookingStatus(), reqVO);
        PageResult<ShopRespVO> result = BeanUtils.toBean(page, ShopRespVO.class);
        if (CollUtil.isNotEmpty(result.getList())) {
            for (ShopRespVO item : result.getList()) {
                fillMiniProgramPath(item);
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOpenRespVO openShop(Long shopId) {
        ShopDO shop = getRequiredInCurrentTenant(shopId);
        staffScopeService.assertShopAccessible(shop.getMerchantId(), shop.getId());
        return doOpen(shop, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeShop(Long shopId) {
        ShopDO shop = getRequiredInCurrentTenant(shopId);
        staffScopeService.assertShopAccessible(shop.getMerchantId(), shop.getId());
        doClose(shop);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShopOpenRespVO forceOpenShop(Long shopId) {
        ShopDO shop = getRequired(shopId);
        assertNormalTenantById(shop.getTenantId());
        return TenantUtils.execute(shop.getTenantId(), () -> doOpen(getRequired(shopId), true));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void forceCloseShop(Long shopId) {
        ShopDO shop = getRequired(shopId);
        assertNormalTenantById(shop.getTenantId());
        TenantUtils.execute(shop.getTenantId(), () -> {
            doClose(getRequired(shopId));
            return null;
        });
        log.info("[forceCloseShop][shopId={}] 运营强制歇业", shopId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelShop(Long shopId) {
        ShopDO shop = getRequired(shopId);
        assertNormalTenantById(shop.getTenantId());
        if (BookingStatusEnum.CANCELLED.getStatus().equals(shop.getBookingStatus())) {
            return;
        }
        ShopDO update = new ShopDO();
        update.setId(shop.getId());
        update.setBookingStatus(BookingStatusEnum.CANCELLED.getStatus());
        TenantUtils.executeIgnore(() -> shopMapper.updateById(update));
        merchantService.refreshStatusByShops(shop.getMerchantId());
        log.info("[cancelShop][shopId={}] 运营注销店铺", shopId);
    }

    @Override
    public PageResult<OpsShopRespVO> getOpsShopPage(OpsShopPageReqVO reqVO) {
        PageResult<ShopDO> page = shopMapper.selectOpsPage(
                reqVO.getTenantId(), reqVO.getMerchantId(), reqVO.getShopCode(),
                reqVO.getName(), reqVO.getBookingStatus(), reqVO);
        if (CollUtil.isEmpty(page.getList())) {
            return PageResult.empty(page.getTotal());
        }
        Set<Long> merchantIds = page.getList().stream()
                .map(ShopDO::getMerchantId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, MerchantDO> merchantMap = CollUtil.isEmpty(merchantIds)
                ? Collections.emptyMap()
                : merchantMapper.selectByIds(merchantIds).stream()
                .collect(Collectors.toMap(MerchantDO::getId, m -> m, (a, b) -> a));
        List<OpsShopRespVO> list = new ArrayList<>(page.getList().size());
        for (ShopDO shop : page.getList()) {
            OpsShopRespVO resp = BeanUtils.toBean(shop, OpsShopRespVO.class);
            if (StrUtil.isNotBlank(shop.getShopCode())) {
                resp.setMiniProgramPath(MINI_PROGRAM_PATH_PREFIX + shop.getShopCode());
            }
            MerchantDO merchant = merchantMap.get(shop.getMerchantId());
            if (merchant != null) {
                resp.setMerchantCode(merchant.getMerchantCode());
                resp.setMerchantShortName(merchant.getShortName());
                resp.setWxMchId(merchant.getWxMchId());
            }
            list.add(resp);
        }
        return new PageResult<>(list, page.getTotal());
    }

    @Override
    public ShopDO getByShopCode(String shopCode) {
        if (StrUtil.isBlank(shopCode)) {
            return null;
        }
        return TenantUtils.executeIgnore(() -> shopMapper.selectByShopCode(shopCode));
    }

    @Override
    public ShopDO getRequired(Long id) {
        ShopDO shop = TenantUtils.executeIgnore(() -> shopMapper.selectById(id));
        if (shop == null) {
            throw exception(SHOP_NOT_EXISTS);
        }
        return shop;
    }

    @Override
    public ShopDO getFirstByMerchantId(Long merchantId) {
        if (merchantId == null) {
            return null;
        }
        return TenantUtils.executeIgnore(() -> shopMapper.selectFirstByMerchantId(merchantId));
    }

    @Override
    public void validateShopAvailable(ShopDO shop) {
        if (shop == null) {
            throw exception(SHOP_NOT_EXISTS);
        }
        if (BookingStatusEnum.CANCELLED.getStatus().equals(shop.getBookingStatus())) {
            throw exception(SHOP_CANCELLED);
        }
        if (BookingStatusEnum.CLOSED.getStatus().equals(shop.getBookingStatus())) {
            throw exception(SHOP_CLOSED);
        }
        if (!BookingStatusEnum.OPEN.getStatus().equals(shop.getBookingStatus())) {
            throw exception(SHOP_NOT_OPEN);
        }
        MerchantDO merchant = merchantService.getRequired(shop.getMerchantId());
        if (BookingStatusEnum.CANCELLED.getStatus().equals(merchant.getStatus())) {
            throw exception(MERCHANT_CANCELLED);
        }
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(shop.getTenantId()));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (CommonStatusEnum.isDisable(tenant.getStatus())) {
            throw exception(TENANT_DISABLED);
        }
    }

    private ShopOpenRespVO doOpen(ShopDO shop, boolean force) {
        assertShopNotCancelled(shop);
        if (BookingStatusEnum.OPEN.getStatus().equals(shop.getBookingStatus())) {
            throw exception(SHOP_ALREADY_OPEN);
        }
        MerchantDO merchant = merchantService.getRequired(shop.getMerchantId());
        assertMerchantNotCancelled(merchant);
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(shop.getTenantId()));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (!force && CommonStatusEnum.isDisable(tenant.getStatus())) {
            throw exception(TENANT_DISABLED);
        }

        List<String> missing = new ArrayList<>();
        Long onShelfCount = roomMapper.selectCountByShopIdAndStatus(shop.getId(),
                RoomStatusEnum.ON_SHELF.getStatus());
        if ((onShelfCount == null || onShelfCount <= 0)
                && CollUtil.size(shopMapper.selectListByMerchantId(merchant.getId())) <= 1) {
            onShelfCount = roomMapper.selectCountByTenantIdAndStatus(shop.getTenantId(),
                    RoomStatusEnum.ON_SHELF.getStatus());
        }
        if (onShelfCount == null || onShelfCount <= 0) {
            missing.add("至少上架 1 个房间");
        }
        if (StrUtil.isBlank(merchant.getWxMchId())) {
            missing.add("配置微信支付商户号");
        }
        if (CollUtil.isNotEmpty(missing)) {
            throw exception(SHOP_OPEN_CONDITION_NOT_MET, String.join("；", missing));
        }

        String shopCode = shop.getShopCode();
        if (StrUtil.isBlank(shopCode)) {
            shopCode = generateShopCode();
        }
        LocalDateTime openedAt = LocalDateTime.now();
        ShopDO update = new ShopDO();
        update.setId(shop.getId());
        update.setShopCode(shopCode);
        update.setBookingStatus(BookingStatusEnum.OPEN.getStatus());
        update.setOpenedAt(openedAt);
        shopMapper.updateById(update);

        // 兼容旧 C 端：默认店首次开业时回填 merchant.tenant_code（停写 booking_status）
        if (StrUtil.isBlank(merchant.getTenantCode())) {
            MerchantDO merchantUpdate = new MerchantDO();
            merchantUpdate.setId(merchant.getId());
            merchantUpdate.setTenantCode(shopCode);
            TenantUtils.executeIgnore(() -> merchantMapper.updateById(merchantUpdate));
        }
        merchantService.refreshStatusByShops(merchant.getId());

        ShopOpenRespVO respVO = new ShopOpenRespVO();
        respVO.setShopCode(shopCode);
        respVO.setMiniProgramPath(MINI_PROGRAM_PATH_PREFIX + shopCode);
        respVO.setOpenedAt(openedAt);
        return respVO;
    }

    private void doClose(ShopDO shop) {
        assertShopNotCancelled(shop);
        if (!BookingStatusEnum.OPEN.getStatus().equals(shop.getBookingStatus())) {
            throw exception(SHOP_NOT_OPEN);
        }
        ShopDO update = new ShopDO();
        update.setId(shop.getId());
        update.setBookingStatus(BookingStatusEnum.CLOSED.getStatus());
        shopMapper.updateById(update);
        merchantService.refreshStatusByShops(shop.getMerchantId());
    }

    private MerchantDO requireMerchantInCurrentTenant(Long merchantId) {
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        MerchantDO merchant = merchantService.getRequired(merchantId);
        if (!Objects.equals(merchant.getTenantId(), tenantId)) {
            throw exception(MERCHANT_NOT_EXISTS);
        }
        return merchant;
    }

    private ShopDO getRequiredInCurrentTenant(Long id) {
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        ShopDO shop = shopMapper.selectById(id);
        if (shop == null || !Objects.equals(shop.getTenantId(), tenantId)) {
            throw exception(SHOP_NOT_EXISTS);
        }
        return shop;
    }

    private void assertShopNotCancelled(ShopDO shop) {
        if (BookingStatusEnum.CANCELLED.getStatus().equals(shop.getBookingStatus())) {
            throw exception(SHOP_CANCELLED);
        }
    }

    private void assertMerchantNotCancelled(MerchantDO merchant) {
        if (BookingStatusEnum.CANCELLED.getStatus().equals(merchant.getStatus())) {
            throw exception(MERCHANT_CANCELLED);
        }
    }

    private void assertNormalTenantById(Long tenantId) {
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(tenantId));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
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

    private ShopRespVO toResp(ShopDO shop) {
        ShopRespVO respVO = BeanUtils.toBean(shop, ShopRespVO.class);
        fillMiniProgramPath(respVO);
        return respVO;
    }

    private void fillMiniProgramPath(ShopRespVO target) {
        if (target != null && StrUtil.isNotBlank(target.getShopCode())) {
            target.setMiniProgramPath(MINI_PROGRAM_PATH_PREFIX + target.getShopCode());
        }
    }

}
