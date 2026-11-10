package cn.iocoder.yudao.module.booking.app.service.room;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.app.controller.room.vo.AppRoomPageReqVO;
import cn.iocoder.yudao.module.booking.app.controller.room.vo.AppRoomRespVO;
import cn.iocoder.yudao.module.booking.app.dal.mysql.room.AppRoomMapper;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomImageDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomImageMapper;
import cn.iocoder.yudao.module.booking.enums.PriceRuleStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomStatusEnum;
import cn.iocoder.yudao.module.booking.service.room.RoomPriceService;
import cn.iocoder.yudao.module.booking.service.room.RoomTagUtils;
import cn.iocoder.yudao.module.booking.service.shop.ShopService;
import cn.iocoder.yudao.module.booking.service.tenant.BookingTenantService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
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
public class AppRoomServiceImpl implements AppRoomService {

    @Resource
    private AppRoomMapper roomMapper;
    @Resource
    private RoomImageMapper roomImageMapper;
    @Resource
    private RoomPriceService roomPriceService;
    @Resource
    private BookingTenantService bookingTenantService;
    @Resource
    private ShopService shopService;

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
