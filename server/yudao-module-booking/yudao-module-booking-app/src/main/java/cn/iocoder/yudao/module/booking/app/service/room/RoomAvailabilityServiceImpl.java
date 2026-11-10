package cn.iocoder.yudao.module.booking.app.service.room;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.framework.tenant.core.util.TenantUtils;
import cn.iocoder.yudao.module.booking.app.controller.room.vo.AppRoomAvailabilityRespVO;
import cn.iocoder.yudao.module.booking.app.controller.tenant.vo.AppTenantHomeRespVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomBusyDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomBusyMapper;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomMapper;
import cn.iocoder.yudao.module.booking.enums.RoomSlotStatusEnum;
import cn.iocoder.yudao.module.booking.enums.RoomStatusEnum;
import cn.iocoder.yudao.module.booking.dal.dataobject.merchant.MerchantDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.shop.ShopDO;
import cn.iocoder.yudao.module.booking.service.merchant.MerchantService;
import cn.iocoder.yudao.module.booking.service.room.RoomLockService;
import cn.iocoder.yudao.module.booking.service.room.RoomPriceService;
import cn.iocoder.yudao.module.booking.service.room.RoomPriceServiceImpl;
import cn.iocoder.yudao.module.booking.service.shop.ShopService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ROOM_NOT_EXISTS;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.ROOM_NOT_ON_SALE;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SHOP_NOT_EXISTS;

/**
 * 房间可约查询：按价格规则切 slot，对照 rb_room_busy 标记 OPEN/SOLD
 */
@Service
@Validated
public class RoomAvailabilityServiceImpl implements RoomAvailabilityService {

    private static final ZoneOffset CST = ZoneOffset.ofHours(8);
    private static final DateTimeFormatter ISO_OFFSET = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");
    private static final LocalTime DEFAULT_OPEN = LocalTime.of(9, 0);
    private static final LocalTime DEFAULT_CLOSE = LocalTime.of(22, 0);

    @Resource
    private RoomMapper roomMapper;
    @Resource
    private RoomBusyMapper roomBusyMapper;
    @Resource
    private RoomPriceService roomPriceService;
    @Resource
    private MerchantService merchantService;
    @Resource
    private ShopService shopService;
    @Resource
    private RoomLockService roomLockService;

    @Override
    public AppRoomAvailabilityRespVO getAvailability(Long roomId, LocalDate date) {
        // 1. 校验房间上架且所属店铺可对外
        RoomDO room = getOnShelfRoom(roomId);
        if (room.getShopId() == null) {
            throw exception(SHOP_NOT_EXISTS);
        }
        ShopDO shop = TenantUtils.executeIgnore(() -> shopService.getRequired(room.getShopId()));
        shopService.validateShopAvailable(shop);
        MerchantDO merchant = merchantService.getRequired(shop.getMerchantId());
        LocalDate queryDate = date != null ? date : LocalDate.now();
        return TenantUtils.execute(room.getTenantId(), () -> buildAvailability(room, merchant, queryDate));
    }

    @Override
    public boolean hasConflict(Long roomId, LocalDateTime startAt, LocalDateTime endAt) {
        if (roomId == null || startAt == null || endAt == null || !endAt.isAfter(startAt)) {
            return true;
        }
        return roomLockService.execute(roomId, () -> CollUtil.isNotEmpty(
                roomBusyMapper.selectOverlap(roomId, startAt, endAt)));
    }

    /**
     * 组装某日 slots
     *
     * @param room     房间
     * @param merchant 商家
     * @param date     日期
     * @return 可约结果
     */
    private AppRoomAvailabilityRespVO buildAvailability(RoomDO room, MerchantDO merchant, LocalDate date) {
        List<RoomPriceRuleDO> rules = roomPriceService.listEnableByRoomIds(Collections.singleton(room.getId()));
        int slotMinutes = roomPriceService.resolveSlotMinutes(rules);
        LocalTime[] hours = resolveBusinessHours(merchant);
        LocalDateTime dayStart = date.atTime(hours[0]);
        LocalDateTime dayEnd = date.atTime(hours[1]);
        LocalDateTime now = LocalDateTime.now();
        List<RoomBusyDO> busyList = roomBusyMapper.selectOverlap(room.getId(), dayStart, dayEnd);

        List<AppRoomAvailabilityRespVO.Slot> slots = new ArrayList<>();
        LocalDateTime cursor = dayStart;
        while (cursor.plusMinutes(slotMinutes).compareTo(dayEnd) <= 0) {
            LocalDateTime slotEnd = cursor.plusMinutes(slotMinutes);
            AppRoomAvailabilityRespVO.Slot slot = new AppRoomAvailabilityRespVO.Slot();
            slot.setStartAt(formatOffset(cursor));
            slot.setEndAt(formatOffset(slotEnd));
            RoomPriceRuleDO matched = roomPriceService.matchRule(rules, cursor, slotEnd);
            slot.setPriceFen(matched != null && matched.getPriceFen() != null ? matched.getPriceFen() : 0);
            slot.setMemberPriceFen(matched != null ? matched.getMemberPriceFen() : null);
            if (overlapsBusy(busyList, cursor, slotEnd)) {
                slot.setStatus(RoomSlotStatusEnum.SOLD.getStatus());
            } else if (!cursor.isAfter(now)) {
                slot.setStatus(RoomSlotStatusEnum.CLOSED.getStatus());
            } else {
                slot.setStatus(RoomSlotStatusEnum.OPEN.getStatus());
            }
            slots.add(slot);
            cursor = slotEnd;
        }

        AppRoomAvailabilityRespVO respVO = new AppRoomAvailabilityRespVO();
        respVO.setDate(date.toString());
        respVO.setSlotMinutes(slotMinutes);
        respVO.setSlots(slots);
        return respVO;
    }

    /**
     * 上架房间，否则抛错
     *
     * @param roomId 房间编号
     * @return 房间
     */
    private RoomDO getOnShelfRoom(Long roomId) {
        RoomDO room = TenantUtils.executeIgnore(() -> roomMapper.selectById(roomId));
        if (room == null) {
            throw exception(ROOM_NOT_EXISTS);
        }
        if (!RoomStatusEnum.ON_SHELF.getStatus().equals(room.getStatus())) {
            throw exception(ROOM_NOT_ON_SALE);
        }
        return room;
    }

    /**
     * 从 config_json.businessHours 解析营业时段，默认 09:00-22:00
     *
     * @param merchant 商家
     * @return [open, close]
     */
    private LocalTime[] resolveBusinessHours(MerchantDO merchant) {
        LocalTime open = DEFAULT_OPEN;
        LocalTime close = DEFAULT_CLOSE;
        if (merchant == null || StrUtil.isBlank(merchant.getConfigJson())) {
            return new LocalTime[]{open, close};
        }
        AppTenantHomeRespVO.HomeConfig home = JsonUtils.parseObject(merchant.getConfigJson(), AppTenantHomeRespVO.HomeConfig.class);
        if (home == null || StrUtil.isBlank(home.getBusinessHours())) {
            return new LocalTime[]{open, close};
        }
        String text = home.getBusinessHours().trim().replace(" ", "");
        String[] parts = text.split("-");
        if (parts.length == 2) {
            LocalTime parsedOpen = RoomPriceServiceImpl.parseTime(parts[0]);
            LocalTime parsedClose = RoomPriceServiceImpl.parseTime(parts[1]);
            if (parsedOpen != null) {
                open = parsedOpen;
            }
            if (parsedClose != null) {
                close = parsedClose;
            }
        }
        if (!close.isAfter(open)) {
            return new LocalTime[]{DEFAULT_OPEN, DEFAULT_CLOSE};
        }
        return new LocalTime[]{open, close};
    }

    /**
     * 时段是否与占用重叠
     *
     * @param busyList 占用
     * @param start    开始
     * @param end      结束
     * @return 是否重叠
     */
    private boolean overlapsBusy(List<RoomBusyDO> busyList, LocalDateTime start, LocalDateTime end) {
        if (CollUtil.isEmpty(busyList)) {
            return false;
        }
        for (RoomBusyDO busy : busyList) {
            if (busy.getStartAt() != null && busy.getEndAt() != null
                    && busy.getStartAt().isBefore(end) && busy.getEndAt().isAfter(start)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 格式化为东八区 ISO-8601
     *
     * @param time 本地时间
     * @return 字符串
     */
    private String formatOffset(LocalDateTime time) {
        return time.atOffset(CST).format(ISO_OFFSET);
    }

}
