package cn.iocoder.yudao.module.booking.service.tenant;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantOpenRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantTenantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsMerchantUpdateProfileReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantPageReqVO;
import cn.iocoder.yudao.module.booking.controller.admin.ops.vo.OpsTenantRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.shop.vo.ShopOpenRespVO;
import cn.iocoder.yudao.module.booking.controller.admin.shop.vo.ShopUpdateReqVO;
import cn.iocoder.yudao.module.booking.controller.app.entry.vo.AppEntryResolveRespVO;
import cn.iocoder.yudao.module.booking.controller.app.merchant.vo.AppMerchantShopsRespVO;
import cn.iocoder.yudao.module.booking.controller.app.shop.vo.AppShopHomeRespVO;
import cn.iocoder.yudao.module.booking.controller.app.tenant.vo.AppTenantHomeRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.merchant.MerchantMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomPriceRuleMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.shop.ShopMapper;
import cn.iocoder.yudao.module.booking.enums.BookingStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomStatusEnum;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.room.RoomTagUtils;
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

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.*;

/**
 * 预约业务租户/商家服务实现。
 * <p>P7：C 端主入口 shop/merchant；旧 tenant 路径兼容委托。
 */
@Service
@Validated
@Slf4j
public class BookingTenantServiceImpl implements BookingTenantService {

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
    private RoomMapper roomMapper;
    @Resource
    private RoomPriceRuleMapper roomPriceRuleMapper;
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
        ShopOpenRespVO opened = shopService.openShop(shop.getId());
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
        shopService.closeShop(shop.getId());
    }

    @Override
    public AppShopHomeRespVO getShopHome(String entryCode) {
        ShopDO shop = resolveShopByEntryCode(entryCode);
        if (shop == null) {
            throw exception(SHOP_NOT_EXISTS);
        }
        MerchantDO merchant = merchantService.getRequired(shop.getMerchantId());
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(shop.getTenantId()));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (CommonStatusEnum.isDisable(tenant.getStatus())
                || BookingStatusEnum.CANCELLED.getStatus().equals(shop.getBookingStatus())
                || BookingStatusEnum.CANCELLED.getStatus().equals(merchant.getStatus())) {
            throw exception(TENANT_DISABLED);
        }
        if (BookingStatusEnum.CLOSED.getStatus().equals(shop.getBookingStatus())) {
            AppShopHomeRespVO closed = new AppShopHomeRespVO();
            closed.setShop(buildShopInfo(tenant, merchant, shop));
            closed.setHome(parseShopHomeConfig(shop.getConfigJson()));
            closed.setRooms(Collections.emptyList());
            return closed;
        }
        shopService.validateShopAvailable(shop);
        AppShopHomeRespVO respVO = new AppShopHomeRespVO();
        respVO.setShop(buildShopInfo(tenant, merchant, shop));
        respVO.setHome(parseShopHomeConfig(shop.getConfigJson()));
        respVO.setRooms(buildShopRoomSummaries(shop));
        return respVO;
    }

    @Override
    @Deprecated
    public AppTenantHomeRespVO getHome(String tenantCode) {
        AppShopHomeRespVO shopHome = getShopHome(tenantCode);
        AppTenantHomeRespVO respVO = new AppTenantHomeRespVO();
        if (shopHome.getShop() != null) {
            AppTenantHomeRespVO.TenantInfo tenantInfo = new AppTenantHomeRespVO.TenantInfo();
            tenantInfo.setCode(shopHome.getShop().getCode());
            tenantInfo.setName(shopHome.getShop().getName());
            tenantInfo.setLogoUrl(shopHome.getShop().getLogoUrl());
            tenantInfo.setStatus(shopHome.getShop().getStatus());
            tenantInfo.setAddress(shopHome.getShop().getAddress());
            tenantInfo.setLatitude(shopHome.getShop().getLatitude());
            tenantInfo.setLongitude(shopHome.getShop().getLongitude());
            tenantInfo.setContactMobile(shopHome.getShop().getContactMobile());
            respVO.setTenant(tenantInfo);
        }
        if (shopHome.getHome() != null) {
            AppTenantHomeRespVO.HomeConfig home = new AppTenantHomeRespVO.HomeConfig();
            home.setBanners(shopHome.getHome().getBanners());
            home.setNotice(shopHome.getHome().getNotice());
            home.setThemeColor(shopHome.getHome().getThemeColor());
            home.setBusinessHours(shopHome.getHome().getBusinessHours());
            home.setCsEnabled(shopHome.getHome().getCsEnabled());
            respVO.setHome(home);
        }
        if (CollUtil.isEmpty(shopHome.getRooms())) {
            respVO.setRooms(Collections.emptyList());
        } else {
            List<AppTenantHomeRespVO.RoomSummary> rooms = new ArrayList<>(shopHome.getRooms().size());
            for (AppShopHomeRespVO.RoomSummary src : shopHome.getRooms()) {
                AppTenantHomeRespVO.RoomSummary summary = new AppTenantHomeRespVO.RoomSummary();
                summary.setId(src.getId());
                summary.setName(src.getName());
                summary.setCoverUrl(src.getCoverUrl());
                summary.setCapacity(src.getCapacity());
                summary.setStartingPriceFen(src.getStartingPriceFen());
                summary.setTags(src.getTags());
                rooms.add(summary);
            }
            respVO.setRooms(rooms);
        }
        return respVO;
    }

    @Override
    public AppMerchantShopsRespVO getMerchantShops(String merchantCode) {
        MerchantDO merchant = merchantService.getByMerchantCode(merchantCode);
        if (merchant == null) {
            throw exception(MERCHANT_NOT_EXISTS);
        }
        if (BookingStatusEnum.CANCELLED.getStatus().equals(merchant.getStatus())) {
            throw exception(MERCHANT_CANCELLED);
        }
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(merchant.getTenantId()));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (CommonStatusEnum.isDisable(tenant.getStatus())) {
            throw exception(TENANT_DISABLED);
        }
        List<ShopDO> shops = TenantUtils.executeIgnore(() -> shopMapper.selectListByMerchantId(merchant.getId()));
        AppMerchantShopsRespVO respVO = new AppMerchantShopsRespVO();
        respVO.setMerchantCode(merchant.getMerchantCode());
        respVO.setName(StrUtil.blankToDefault(merchant.getShortName(), tenant.getName()));
        respVO.setLogoUrl(merchant.getLogoUrl());
        if (CollUtil.isEmpty(shops)) {
            respVO.setShops(Collections.emptyList());
            return respVO;
        }
        List<AppMerchantShopsRespVO.ShopItem> items = new ArrayList<>(shops.size());
        for (ShopDO shop : shops) {
            if (BookingStatusEnum.CANCELLED.getStatus().equals(shop.getBookingStatus())) {
                continue;
            }
            AppMerchantShopsRespVO.ShopItem item = new AppMerchantShopsRespVO.ShopItem();
            item.setShopCode(shop.getShopCode());
            item.setName(shop.getName());
            item.setLogoUrl(StrUtil.blankToDefault(shop.getLogoUrl(), merchant.getLogoUrl()));
            item.setAddress(shop.getAddress());
            item.setStatus(shop.getBookingStatus());
            AppShopHomeRespVO.HomeConfig cfg = parseShopHomeConfig(shop.getConfigJson());
            item.setBusinessHours(cfg.getBusinessHours());
            items.add(item);
        }
        respVO.setShops(items);
        return respVO;
    }

    @Override
    public AppEntryResolveRespVO resolveEntry(String code) {
        if (StrUtil.isBlank(code)) {
            throw exception(SHOP_NOT_EXISTS);
        }
        String trimmed = code.trim();
        ShopDO shop = shopService.getByShopCode(trimmed);
        if (shop != null) {
            AppEntryResolveRespVO resp = new AppEntryResolveRespVO();
            resp.setType(AppEntryResolveRespVO.TYPE_SHOP);
            resp.setShopCode(shop.getShopCode());
            resp.setName(shop.getName());
            return resp;
        }
        MerchantDO byMerchantCode = merchantService.getByMerchantCode(trimmed);
        if (byMerchantCode != null) {
            AppEntryResolveRespVO resp = new AppEntryResolveRespVO();
            resp.setType(AppEntryResolveRespVO.TYPE_MERCHANT);
            resp.setMerchantCode(byMerchantCode.getMerchantCode());
            resp.setName(byMerchantCode.getShortName());
            return resp;
        }
        // 兼容旧企业码 → 默认店
        ShopDO legacyShop = resolveShopByEntryCode(trimmed);
        if (legacyShop != null) {
            AppEntryResolveRespVO resp = new AppEntryResolveRespVO();
            resp.setType(AppEntryResolveRespVO.TYPE_SHOP);
            resp.setShopCode(legacyShop.getShopCode());
            resp.setName(legacyShop.getName());
            return resp;
        }
        throw exception(SHOP_NOT_EXISTS);
    }

    @Override
    public MerchantDO getByTenantCode(String tenantCode) {
        ShopDO shop = resolveShopByEntryCode(tenantCode);
        if (shop != null) {
            return merchantService.getRequired(shop.getMerchantId());
        }
        return merchantService.getByTenantCode(tenantCode);
    }

    @Override
    public void validateOpen(MerchantDO merchant) {
        if (merchant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (BookingStatusEnum.CANCELLED.getStatus().equals(merchant.getStatus())) {
            throw exception(MERCHANT_CANCELLED);
        }
        TenantDO tenant = TenantUtils.executeIgnore(() -> tenantMapper.selectById(merchant.getTenantId()));
        if (tenant == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        if (CommonStatusEnum.isDisable(tenant.getStatus())) {
            throw exception(TENANT_DISABLED);
        }
        ShopDO shop = shopService.getFirstByMerchantId(merchant.getId());
        if (shop != null) {
            shopService.validateShopAvailable(shop);
            return;
        }
        String status = merchant.getBookingStatus();
        if (BookingStatusEnum.CLOSED.getStatus().equals(status)) {
            throw exception(TENANT_CLOSED);
        }
        if (!BookingStatusEnum.OPEN.getStatus().equals(status)) {
            throw exception(TENANT_NOT_OPEN);
        }
    }

    @Override
    public PageResult<OpsTenantRespVO> getOpsBookingPage(OpsTenantPageReqVO reqVO) {
        Map<Long, TenantDO> tenantMap;
        if (StrUtil.isNotBlank(reqVO.getName())) {
            List<TenantDO> tenants = TenantUtils.executeIgnore(() -> tenantMapper.selectList(
                    new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<TenantDO>()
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
            cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<MerchantDO> wrapper =
                    new cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX<MerchantDO>()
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
                shopService.forceCloseShop(shop.getId());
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

    @Override
    public ShopDO resolveShopByEntryCode(String entryCode) {
        if (StrUtil.isBlank(entryCode)) {
            return null;
        }
        ShopDO shop = shopService.getByShopCode(entryCode);
        if (shop != null) {
            return shop;
        }
        MerchantDO merchant = merchantService.getByTenantCode(entryCode);
        if (merchant == null) {
            return null;
        }
        return shopService.getFirstByMerchantId(merchant.getId());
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

    private void applyShopProfile(ShopDO shop, String address, java.math.BigDecimal latitude,
                                  java.math.BigDecimal longitude, String configJson, String logoUrl) {
        ShopUpdateReqVO updateReqVO = new ShopUpdateReqVO();
        updateReqVO.setId(shop.getId());
        updateReqVO.setName(shop.getName());
        updateReqVO.setLogoUrl(StrUtil.blankToDefault(logoUrl, shop.getLogoUrl()));
        updateReqVO.setAddress(address);
        updateReqVO.setLatitude(latitude);
        updateReqVO.setLongitude(longitude);
        updateReqVO.setConfigJson(configJson);
        TenantUtils.execute(shop.getTenantId(), () -> {
            shopService.updateShop(updateReqVO);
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

    private AppShopHomeRespVO.ShopInfo buildShopInfo(TenantDO tenant, MerchantDO merchant, ShopDO shop) {
        AppShopHomeRespVO.ShopInfo info = new AppShopHomeRespVO.ShopInfo();
        info.setCode(StrUtil.blankToDefault(shop.getShopCode(), merchant.getTenantCode()));
        info.setName(StrUtil.blankToDefault(shop.getName(),
                StrUtil.blankToDefault(merchant.getShortName(), tenant.getName())));
        info.setLogoUrl(StrUtil.blankToDefault(shop.getLogoUrl(), merchant.getLogoUrl()));
        info.setStatus(shop.getBookingStatus());
        info.setAddress(shop.getAddress());
        info.setLatitude(shop.getLatitude());
        info.setLongitude(shop.getLongitude());
        info.setContactMobile(tenant.getContactMobile());
        info.setMerchantCode(merchant.getMerchantCode());
        return info;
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

    private AppShopHomeRespVO.HomeConfig parseShopHomeConfig(String configJson) {
        AppShopHomeRespVO.HomeConfig home = new AppShopHomeRespVO.HomeConfig();
        home.setBanners(Collections.emptyList());
        home.setCsEnabled(false);
        if (StrUtil.isBlank(configJson)) {
            return home;
        }
        AppShopHomeRespVO.HomeConfig parsed = JsonUtils.parseObject(configJson, AppShopHomeRespVO.HomeConfig.class);
        if (parsed == null) {
            return home;
        }
        if (parsed.getBanners() == null) {
            parsed.setBanners(Collections.emptyList());
        }
        if (parsed.getCsEnabled() == null) {
            parsed.setCsEnabled(false);
        }
        return parsed;
    }

    private List<AppShopHomeRespVO.RoomSummary> buildShopRoomSummaries(ShopDO shop) {
        return TenantUtils.execute(shop.getTenantId(), () -> {
            List<RoomDO> rooms = roomMapper.selectListByShopIdAndStatus(shop.getId(),
                    RoomStatusEnum.ON_SHELF.getStatus());
            if (CollUtil.isEmpty(rooms)) {
                rooms = roomMapper.selectListByTenantIdAndStatus(shop.getTenantId(),
                        RoomStatusEnum.ON_SHELF.getStatus());
            }
            if (CollUtil.isEmpty(rooms)) {
                return Collections.emptyList();
            }
            Set<Long> roomIds = rooms.stream().map(RoomDO::getId).collect(Collectors.toSet());
            Map<Long, Integer> startingPriceMap = buildStartingPriceMap(roomIds);
            List<AppShopHomeRespVO.RoomSummary> list = new ArrayList<>(rooms.size());
            for (RoomDO room : rooms) {
                AppShopHomeRespVO.RoomSummary summary = new AppShopHomeRespVO.RoomSummary();
                summary.setId(room.getId());
                summary.setName(room.getName());
                summary.setCoverUrl(room.getCoverUrl());
                summary.setCapacity(room.getCapacity());
                summary.setStartingPriceFen(startingPriceMap.getOrDefault(room.getId(), 0));
                summary.setTags(RoomTagUtils.parseTags(room.getTags()));
                list.add(summary);
            }
            return list;
        });
    }

    private Map<Long, Integer> buildStartingPriceMap(Set<Long> roomIds) {
        if (CollUtil.isEmpty(roomIds)) {
            return Collections.emptyMap();
        }
        List<RoomPriceRuleDO> rules = roomPriceRuleMapper.selectEnableListByRoomIds(roomIds);
        Map<Long, Integer> map = new HashMap<>();
        for (RoomPriceRuleDO rule : rules) {
            if (rule.getPriceFen() == null) {
                continue;
            }
            map.merge(rule.getRoomId(), rule.getPriceFen(), Math::min);
        }
        return map;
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
