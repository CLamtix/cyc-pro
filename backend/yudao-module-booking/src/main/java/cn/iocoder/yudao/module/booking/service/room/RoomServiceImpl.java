package cn.iocoder.yudao.module.booking.service.room;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.*;
import cn.iocoder.yudao.module.booking.controller.app.room.vo.AppRoomPageReqVO;
import cn.iocoder.yudao.module.booking.controller.app.room.vo.AppRoomRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomImageDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomBusyMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomImageMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.enums.PriceRuleStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomStatusEnum;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.framework.scope.StaffScopeService;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.shop.ShopService;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import cn.iocoder.yudao.module.booking.util.BookingFileHelper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.*;

/**
 * 房间服务实现
 */
@Service
@Validated
@Slf4j
public class RoomServiceImpl implements RoomService {

    @Resource
    private RoomMapper roomMapper;
    @Resource
    private RoomImageMapper roomImageMapper;
    @Resource
    private RoomBusyMapper roomBusyMapper;
    @Resource
    private RoomPriceService roomPriceService;
    @Resource
    private BookingTenantService bookingTenantService;
    @Resource
    private MerchantService merchantService;
    @Resource
    private ShopService shopService;
    @Resource
    private BookingFileHelper bookingFileHelper;
    @Resource
    private StaffScopeService staffScopeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRoom(MerchantRoomCreateReqVO reqVO) {
        // 1. 校验店铺归属当前租户 + StaffScope
        ShopDO shop = requireShopInCurrentTenant(reqVO.getShopId());
        staffScopeService.assertShopAccessible(shop.getMerchantId(), shop.getId());
        MerchantDO merchant = merchantService.getRequired(shop.getMerchantId());
        // 2. temp 图片落租户目录
        List<String> imageUrls = bookingFileHelper.promoteUrls(reqVO.getImageUrls(), merchant);
        String coverUrl = resolveCoverUrl(bookingFileHelper.promoteUrl(reqVO.getCoverUrl(), merchant), imageUrls);
        // 3. 写入房间，默认草稿
        RoomDO room = new RoomDO();
        room.setMerchantId(shop.getMerchantId());
        room.setShopId(shop.getId());
        room.setName(reqVO.getName());
        room.setDescription(reqVO.getDescription());
        room.setCoverUrl(coverUrl);
        room.setCapacity(reqVO.getCapacity());
        room.setTags(RoomTagUtils.formatTags(reqVO.getTags()));
        room.setAreaSqm(reqVO.getAreaSqm());
        room.setStatus(RoomStatusEnum.DRAFT.getStatus());
        room.setSortNo(reqVO.getSortNo() != null ? reqVO.getSortNo() : 0);
        roomMapper.insert(room);
        // 4. 写入相册
        replaceImages(room.getId(), imageUrls);
        // 5. 写入价格规则
        roomPriceService.replaceRules(room.getId(), reqVO.getPriceRules());
        return room.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRoom(MerchantRoomUpdateReqVO reqVO) {
        // 1. 校验存在 + 范围
        RoomDO room = validateRoomExists(reqVO.getId());
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        MerchantDO merchant = merchantService.getRequired(room.getMerchantId());
        // 2. temp 封面落租户目录
        String coverUrl = bookingFileHelper.promoteUrl(reqVO.getCoverUrl(), merchant);
        // 3. 更新基础字段
        RoomDO update = new RoomDO();
        update.setId(reqVO.getId());
        update.setName(reqVO.getName());
        update.setDescription(reqVO.getDescription());
        update.setCoverUrl(coverUrl);
        update.setCapacity(reqVO.getCapacity());
        update.setTags(RoomTagUtils.formatTags(reqVO.getTags()));
        update.setAreaSqm(reqVO.getAreaSqm());
        update.setSortNo(reqVO.getSortNo());
        roomMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoom(Long id) {
        // 1. 校验存在 + 范围
        RoomDO room = validateRoomExists(id);
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        // 2. 上架中不可删
        if (RoomStatusEnum.ON_SHELF.getStatus().equals(room.getStatus())) {
            throw exception(ROOM_STATUS_NOT_ALLOWED, "请先下架再删除");
        }
        // 3. 存在未释放占用不可删
        if (roomAvailabilityHasActiveBusy(id)) {
            throw exception(ROOM_HAS_ACTIVE_BUSY);
        }
        // 4. 逻辑删除房间、图片、规则
        roomMapper.deleteById(id);
        roomImageMapper.deleteByRoomId(id);
        roomPriceService.replaceRules(id, Collections.emptyList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(MerchantRoomUpdateStatusReqVO reqVO) {
        // 1. 校验房间 + 范围
        RoomDO room = validateRoomExists(reqVO.getId());
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        String target = reqVO.getStatus();
        // 2. 仅允许上架/下架
        if (!RoomStatusEnum.ON_SHELF.getStatus().equals(target)
                && !RoomStatusEnum.OFF_SHELF.getStatus().equals(target)) {
            throw exception(ROOM_STATUS_NOT_ALLOWED, "仅支持上架或下架");
        }
        if (target.equals(room.getStatus())) {
            return;
        }
        // 3. 上架须有启用价格规则
        if (RoomStatusEnum.ON_SHELF.getStatus().equals(target)) {
            List<RoomPriceRuleDO> rules = roomPriceService.listEnableByRoomIds(Collections.singleton(room.getId()));
            if (CollUtil.isEmpty(rules)) {
                throw exception(ROOM_PRICE_RULE_REQUIRED);
            }
        }
        // 4. 更新状态
        RoomDO update = new RoomDO();
        update.setId(room.getId());
        update.setStatus(target);
        roomMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePriceRules(MerchantRoomUpdatePriceRulesReqVO reqVO) {
        RoomDO room = validateRoomExists(reqVO.getId());
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        roomPriceService.replaceRules(reqVO.getId(), reqVO.getPriceRules());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateImages(MerchantRoomUpdateImagesReqVO reqVO) {
        RoomDO room = validateRoomExists(reqVO.getId());
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        MerchantDO merchant = merchantService.getRequired(room.getMerchantId());
        List<String> imageUrls = bookingFileHelper.promoteUrls(reqVO.getImageUrls(), merchant);
        replaceImages(reqVO.getId(), imageUrls);
        // 封面为空时用相册第一张补齐
        if (StrUtil.isBlank(room.getCoverUrl()) && CollUtil.isNotEmpty(imageUrls)) {
            RoomDO update = new RoomDO();
            update.setId(room.getId());
            update.setCoverUrl(imageUrls.get(0));
            roomMapper.updateById(update);
        }
    }

    @Override
    public MerchantRoomRespVO getMerchantRoom(Long id) {
        RoomDO room = validateRoomExists(id);
        staffScopeService.assertShopAccessible(room.getMerchantId(), room.getShopId());
        Map<Long, Integer> priceMap = roomPriceService.buildStartingPriceMap(Collections.singleton(id));
        MerchantRoomRespVO respVO = toMerchantResp(room, priceMap.getOrDefault(id, 0));
        respVO.setImageUrls(listImageUrls(id));
        respVO.setPriceRules(toMerchantPriceRules(roomPriceService.listByRoomId(id)));
        return respVO;
    }

    @Override
    public PageResult<MerchantRoomRespVO> getMerchantRoomPage(MerchantRoomPageReqVO reqVO) {
        Long[] filter = staffScopeService.applyFilter(reqVO.getMerchantId(), reqVO.getShopId());
        reqVO.setMerchantId(filter[0]);
        reqVO.setShopId(filter[1]);
        PageResult<RoomDO> page = roomMapper.selectPage(reqVO);
        if (CollUtil.isEmpty(page.getList())) {
            return PageResult.empty(page.getTotal());
        }
        Set<Long> roomIds = page.getList().stream().map(RoomDO::getId).collect(Collectors.toSet());
        Map<Long, Integer> priceMap = roomPriceService.buildStartingPriceMap(roomIds);
        List<MerchantRoomRespVO> list = new ArrayList<>(page.getList().size());
        for (RoomDO room : page.getList()) {
            list.add(toMerchantResp(room, priceMap.getOrDefault(room.getId(), 0)));
        }
        return new PageResult<>(list, page.getTotal());
    }

    @Override
    public List<AppRoomRespVO> getAppRoomList(String entryCode) {
        // 1. 入口码 → 店铺，校验可对外
        ShopDO shop = requireAvailableShop(entryCode);
        // 2. 本店上架房间摘要
        return TenantUtils.execute(shop.getTenantId(), () -> {
            List<RoomDO> rooms = roomMapper.selectListByShopIdAndStatus(shop.getId(),
                    RoomStatusEnum.ON_SHELF.getStatus());
            return toAppSummaries(rooms);
        });
    }

    @Override
    public PageResult<AppRoomRespVO> getAppRoomPage(AppRoomPageReqVO reqVO) {
        // 1. 入口码 → 店铺，校验可对外
        String entryCode = StrUtil.blankToDefault(reqVO.getShopCode(), reqVO.getTenantCode());
        ShopDO shop = requireAvailableShop(entryCode);
        // 2. 本店上架房间分页
        return TenantUtils.execute(shop.getTenantId(), () -> {
            PageResult<RoomDO> page = roomMapper.selectAppPage(reqVO, shop.getId(),
                    RoomStatusEnum.ON_SHELF.getStatus());
            if (CollUtil.isEmpty(page.getList())) {
                return PageResult.empty(page.getTotal());
            }
            return new PageResult<>(toAppSummaries(page.getList()), page.getTotal());
        });
    }

    @Override
    public AppRoomRespVO getAppRoom(Long id) {
        // 1. 忽略租户隔离取房间
        RoomDO room = TenantUtils.executeIgnore(() -> roomMapper.selectById(id));
        if (room == null) {
            throw exception(ROOM_NOT_EXISTS);
        }
        if (!RoomStatusEnum.ON_SHELF.getStatus().equals(room.getStatus())) {
            throw exception(ROOM_NOT_ON_SALE);
        }
        // 2. 校验所属店铺开业后组装详情
        return TenantUtils.execute(room.getTenantId(), () -> buildAppDetail(room));
    }

    @Override
    public RoomDO validateRoomExists(Long id) {
        RoomDO room = roomMapper.selectById(id);
        if (room == null) {
            throw exception(ROOM_NOT_EXISTS);
        }
        return room;
    }

    /**
     * 入口码解析为可对外店铺
     *
     * @param entryCode shopCode，兼容旧 tenantCode
     * @return 店铺
     */
    private ShopDO requireAvailableShop(String entryCode) {
        ShopDO shop = bookingTenantService.resolveShopByEntryCode(entryCode);
        if (shop == null) {
            throw exception(TENANT_NOT_EXISTS);
        }
        shopService.validateShopAvailable(shop);
        return shop;
    }

    /**
     * 组装 C 端详情（调用方已进入租户上下文）
     *
     * @param room 房间
     * @return 详情
     */
    private AppRoomRespVO buildAppDetail(RoomDO room) {
        ShopDO shop = shopService.getRequired(room.getShopId());
        shopService.validateShopAvailable(shop);
        Map<Long, Integer> priceMap = roomPriceService.buildStartingPriceMap(Collections.singleton(room.getId()));
        AppRoomRespVO respVO = toAppSummary(room, priceMap.getOrDefault(room.getId(), 0));
        respVO.setDescription(room.getDescription());
        respVO.setAreaSqm(room.getAreaSqm());
        respVO.setImageUrls(listImageUrls(room.getId()));
        List<RoomPriceRuleDO> rules = roomPriceService.listEnableByRoomIds(Collections.singleton(room.getId()));
        respVO.setPriceRules(toAppPriceRules(rules));
        return respVO;
    }

    /**
     * 校验店铺属于当前登录租户
     *
     * @param shopId 店铺编号
     * @return 店铺
     */
    private ShopDO requireShopInCurrentTenant(Long shopId) {
        if (shopId == null) {
            throw exception(SHOP_NOT_EXISTS);
        }
        ShopDO shop = shopService.getRequired(shopId);
        Long tenantId = TenantContextHolder.getRequiredTenantId();
        if (!Objects.equals(shop.getTenantId(), tenantId)) {
            throw exception(SHOP_NOT_EXISTS);
        }
        return shop;
    }

    /**
     * 是否存在未释放占用
     *
     * @param roomId 房间编号
     * @return true 存在
     */
    private boolean roomAvailabilityHasActiveBusy(Long roomId) {
        LocalDateTime from = LocalDateTime.now().minusYears(1);
        LocalDateTime to = LocalDateTime.now().plusYears(2);
        return CollUtil.isNotEmpty(roomBusyMapper.selectOverlap(roomId, from, to));
    }

    /**
     * 全量替换相册
     *
     * @param roomId    房间编号
     * @param imageUrls URL 列表
     */
    private void replaceImages(Long roomId, List<String> imageUrls) {
        roomImageMapper.deleteByRoomId(roomId);
        if (CollUtil.isEmpty(imageUrls)) {
            return;
        }
        int sort = 0;
        for (String url : imageUrls) {
            if (StrUtil.isBlank(url)) {
                continue;
            }
            RoomImageDO image = new RoomImageDO();
            image.setRoomId(roomId);
            image.setUrl(url.trim());
            image.setSortNo(sort++);
            roomImageMapper.insert(image);
        }
    }

    /**
     * 封面：显式 cover 优先，否则相册第一张
     *
     * @param coverUrl  封面
     * @param imageUrls 相册
     * @return 封面
     */
    private String resolveCoverUrl(String coverUrl, List<String> imageUrls) {
        if (StrUtil.isNotBlank(coverUrl)) {
            return coverUrl;
        }
        if (CollUtil.isNotEmpty(imageUrls)) {
            return imageUrls.get(0);
        }
        return null;
    }

    /**
     * 房间图片 URL 列表
     *
     * @param roomId 房间编号
     * @return URL
     */
    private List<String> listImageUrls(Long roomId) {
        List<RoomImageDO> images = roomImageMapper.selectListByRoomId(roomId);
        if (CollUtil.isEmpty(images)) {
            return Collections.emptyList();
        }
        return images.stream().map(RoomImageDO::getUrl).filter(StrUtil::isNotBlank).collect(Collectors.toList());
    }

    /**
     * 转管理端 VO
     *
     * @param room             房间
     * @param startingPriceFen 起价
     * @return VO
     */
    private MerchantRoomRespVO toMerchantResp(RoomDO room, Integer startingPriceFen) {
        MerchantRoomRespVO respVO = BeanUtils.toBean(room, MerchantRoomRespVO.class);
        respVO.setTags(RoomTagUtils.parseTags(room.getTags()));
        respVO.setStartingPriceFen(startingPriceFen != null ? startingPriceFen : 0);
        return respVO;
    }

    /**
     * 转管理端价格规则
     *
     * @param rules DO
     * @return VO
     */
    private List<MerchantRoomRespVO.PriceRule> toMerchantPriceRules(List<RoomPriceRuleDO> rules) {
        if (CollUtil.isEmpty(rules)) {
            return Collections.emptyList();
        }
        List<MerchantRoomRespVO.PriceRule> list = new ArrayList<>(rules.size());
        for (RoomPriceRuleDO rule : rules) {
            MerchantRoomRespVO.PriceRule item = new MerchantRoomRespVO.PriceRule();
            item.setId(rule.getId());
            item.setRuleType(rule.getRuleType());
            item.setDayType(rule.getDayType());
            item.setStartTime(RoomPriceServiceImpl.formatTime(rule.getStartTime()));
            item.setEndTime(RoomPriceServiceImpl.formatTime(rule.getEndTime()));
            item.setDurationMinutes(rule.getDurationMinutes());
            item.setPriceFen(rule.getPriceFen());
            item.setMemberPriceFen(rule.getMemberPriceFen());
            item.setDepositFen(rule.getDepositFen());
            item.setPriority(rule.getPriority());
            item.setStatus(rule.getStatus());
            list.add(item);
        }
        return list;
    }

    /**
     * 批量转 C 端摘要
     *
     * @param rooms 房间
     * @return 摘要列表
     */
    private List<AppRoomRespVO> toAppSummaries(List<RoomDO> rooms) {
        if (CollUtil.isEmpty(rooms)) {
            return Collections.emptyList();
        }
        Set<Long> roomIds = rooms.stream().map(RoomDO::getId).collect(Collectors.toSet());
        Map<Long, Integer> priceMap = roomPriceService.buildStartingPriceMap(roomIds);
        List<AppRoomRespVO> list = new ArrayList<>(rooms.size());
        for (RoomDO room : rooms) {
            list.add(toAppSummary(room, priceMap.getOrDefault(room.getId(), 0)));
        }
        return list;
    }

    /**
     * C 端摘要
     *
     * @param room             房间
     * @param startingPriceFen 起价
     * @return VO
     */
    private AppRoomRespVO toAppSummary(RoomDO room, Integer startingPriceFen) {
        AppRoomRespVO respVO = new AppRoomRespVO();
        respVO.setId(room.getId());
        respVO.setName(room.getName());
        respVO.setCoverUrl(room.getCoverUrl());
        respVO.setCapacity(room.getCapacity());
        respVO.setTags(RoomTagUtils.parseTags(room.getTags()));
        respVO.setStartingPriceFen(startingPriceFen != null ? startingPriceFen : 0);
        return respVO;
    }

    /**
     * C 端价格规则
     *
     * @param rules DO
     * @return VO
     */
    private List<AppRoomRespVO.PriceRule> toAppPriceRules(List<RoomPriceRuleDO> rules) {
        if (CollUtil.isEmpty(rules)) {
            return Collections.emptyList();
        }
        List<AppRoomRespVO.PriceRule> list = new ArrayList<>();
        for (RoomPriceRuleDO rule : rules) {
            if (!PriceRuleStatusEnum.ENABLE.getStatus().equals(rule.getStatus())) {
                continue;
            }
            AppRoomRespVO.PriceRule item = new AppRoomRespVO.PriceRule();
            item.setRuleType(rule.getRuleType());
            item.setDayType(rule.getDayType());
            item.setDurationMinutes(rule.getDurationMinutes());
            item.setPriceFen(rule.getPriceFen());
            item.setMemberPriceFen(rule.getMemberPriceFen());
            item.setDepositFen(rule.getDepositFen());
            list.add(item);
        }
        return list;
    }

}
