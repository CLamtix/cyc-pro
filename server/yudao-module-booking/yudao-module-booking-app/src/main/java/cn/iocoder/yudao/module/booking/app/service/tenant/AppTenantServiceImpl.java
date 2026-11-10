package cn.iocoder.yudao.module.booking.app.service.tenant;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.app.controller.entry.vo.AppEntryResolveRespVO;
import cn.iocoder.yudao.module.booking.app.controller.merchant.vo.AppMerchantShopsRespVO;
import cn.iocoder.yudao.module.booking.app.controller.shop.vo.AppShopHomeRespVO;
import cn.iocoder.yudao.module.booking.app.controller.tenant.vo.AppTenantHomeRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomPriceRuleMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.shop.ShopMapper;
import cn.iocoder.yudao.module.booking.enums.BookingStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomStatusEnum;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.room.RoomTagUtils;
import cn.iocoder.yudao.module.booking.service.shop.ShopService;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import cn.iocoder.yudao.module.system.dal.dataobject.tenant.TenantDO;
import cn.iocoder.yudao.module.system.dal.mysql.tenant.TenantMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.MERCHANT_CANCELLED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.MERCHANT_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SHOP_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_DISABLED;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.TENANT_NOT_EXISTS;

/**
 * C 端店铺主页、商户选店与入口码解析实现
 */
@Service
@Validated
public class AppTenantServiceImpl implements AppTenantService {

    @Resource
    private TenantMapper tenantMapper;
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private MerchantService merchantService;
    @Resource
    private BookingTenantService bookingTenantService;
    @Resource
    private ShopService shopService;
    @Resource
    private RoomMapper roomMapper;
    @Resource
    private RoomPriceRuleMapper roomPriceRuleMapper;

    @Override
    public AppShopHomeRespVO getShopHome(String entryCode) {
        ShopDO shop = bookingTenantService.resolveShopByEntryCode(entryCode);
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
        ShopDO legacyShop = bookingTenantService.resolveShopByEntryCode(trimmed);
        if (legacyShop != null) {
            AppEntryResolveRespVO resp = new AppEntryResolveRespVO();
            resp.setType(AppEntryResolveRespVO.TYPE_SHOP);
            resp.setShopCode(legacyShop.getShopCode());
            resp.setName(legacyShop.getName());
            return resp;
        }
        throw exception(SHOP_NOT_EXISTS);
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

}
