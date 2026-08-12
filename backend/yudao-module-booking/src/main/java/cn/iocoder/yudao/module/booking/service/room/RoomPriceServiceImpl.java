package cn.iocoder.yudao.module.booking.service.room;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.booking.controller.admin.merchant.vo.MerchantRoomPriceRuleSaveReqVO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
import cn.iocoder.yudao.module.booking.dal.mysql.room.RoomPriceRuleMapper;
import cn.iocoder.yudao.module.booking.enums.PriceRuleDayTypeEnum;
import cn.iocoder.yudao.module.booking.enums.PriceRuleStatusEnum;
import cn.iocoder.yudao.module.booking.enums.PriceRuleTypeEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * 房间价格规则服务实现
 */
@Service
@Validated
public class RoomPriceServiceImpl implements RoomPriceService {

    private static final int DEFAULT_SLOT_MINUTES = 60;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter TIME_FMT_SHORT = DateTimeFormatter.ofPattern("HH:mm");

    @Resource
    private RoomPriceRuleMapper roomPriceRuleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replaceRules(Long roomId, List<MerchantRoomPriceRuleSaveReqVO> rules) {
        // 1. 删除旧规则
        roomPriceRuleMapper.deleteByRoomId(roomId);
        if (CollUtil.isEmpty(rules)) {
            return;
        }
        // 2. 插入新规则
        int index = 0;
        for (MerchantRoomPriceRuleSaveReqVO item : rules) {
            RoomPriceRuleDO row = new RoomPriceRuleDO();
            row.setRoomId(roomId);
            row.setRuleType(StrUtil.blankToDefault(item.getRuleType(), PriceRuleTypeEnum.HOURLY.getType()));
            row.setDayType(StrUtil.blankToDefault(item.getDayType(), PriceRuleDayTypeEnum.ALL.getType()));
            row.setStartTime(parseTime(item.getStartTime()));
            row.setEndTime(parseTime(item.getEndTime()));
            row.setDurationMinutes(item.getDurationMinutes() != null ? item.getDurationMinutes() : DEFAULT_SLOT_MINUTES);
            row.setPriceFen(item.getPriceFen() != null ? item.getPriceFen() : 0);
            row.setMemberPriceFen(item.getMemberPriceFen());
            row.setDepositFen(item.getDepositFen() != null ? item.getDepositFen() : 0);
            row.setPriority(item.getPriority() != null ? item.getPriority() : index);
            row.setStatus(StrUtil.blankToDefault(item.getStatus(), PriceRuleStatusEnum.ENABLE.getStatus()));
            roomPriceRuleMapper.insert(row);
            index++;
        }
    }

    @Override
    public List<RoomPriceRuleDO> listByRoomId(Long roomId) {
        return roomPriceRuleMapper.selectListByRoomId(roomId);
    }

    @Override
    public List<RoomPriceRuleDO> listEnableByRoomIds(Collection<Long> roomIds) {
        if (CollUtil.isEmpty(roomIds)) {
            return Collections.emptyList();
        }
        return roomPriceRuleMapper.selectEnableListByRoomIds(roomIds);
    }

    @Override
    public Map<Long, Integer> buildStartingPriceMap(Collection<Long> roomIds) {
        if (CollUtil.isEmpty(roomIds)) {
            return Collections.emptyMap();
        }
        List<RoomPriceRuleDO> rules = listEnableByRoomIds(roomIds);
        Map<Long, Integer> map = new HashMap<>();
        for (RoomPriceRuleDO rule : rules) {
            if (rule.getPriceFen() == null) {
                continue;
            }
            map.merge(rule.getRoomId(), rule.getPriceFen(), Math::min);
        }
        return map;
    }

    @Override
    public RoomPriceRuleDO matchRule(List<RoomPriceRuleDO> rules, LocalDateTime startAt, LocalDateTime endAt) {
        if (CollUtil.isEmpty(rules) || startAt == null || endAt == null) {
            return null;
        }
        RoomPriceRuleDO matched = null;
        for (RoomPriceRuleDO rule : rules) {
            if (!PriceRuleStatusEnum.ENABLE.getStatus().equals(rule.getStatus())) {
                continue;
            }
            if (!matchDayType(rule.getDayType(), startAt.getDayOfWeek())) {
                continue;
            }
            if (!matchTimeRange(rule, startAt.toLocalTime(), endAt.toLocalTime())) {
                continue;
            }
            if (matched == null || comparePriority(rule, matched) > 0) {
                matched = rule;
            }
        }
        return matched;
    }

    @Override
    public int matchPriceFen(List<RoomPriceRuleDO> rules, LocalDateTime startAt, LocalDateTime endAt) {
        RoomPriceRuleDO matched = matchRule(rules, startAt, endAt);
        return matched != null && matched.getPriceFen() != null ? matched.getPriceFen() : 0;
    }

    @Override
    public int resolveSlotMinutes(List<RoomPriceRuleDO> rules) {
        if (CollUtil.isEmpty(rules)) {
            return DEFAULT_SLOT_MINUTES;
        }
        RoomPriceRuleDO best = null;
        for (RoomPriceRuleDO rule : rules) {
            if (!PriceRuleStatusEnum.ENABLE.getStatus().equals(rule.getStatus())) {
                continue;
            }
            String type = rule.getRuleType();
            if (!PriceRuleTypeEnum.HOURLY.getType().equals(type) && !PriceRuleTypeEnum.SLOT.getType().equals(type)) {
                continue;
            }
            if (rule.getDurationMinutes() == null || rule.getDurationMinutes() <= 0) {
                continue;
            }
            if (best == null || comparePriority(rule, best) > 0) {
                best = rule;
            }
        }
        return best != null ? best.getDurationMinutes() : DEFAULT_SLOT_MINUTES;
    }

    /**
     * 优先级越大越优先；相同则 id 更小优先
     *
     * @param a 规则 a
     * @param b 规则 b
     * @return 正数表示 a 更优先
     */
    private int comparePriority(RoomPriceRuleDO a, RoomPriceRuleDO b) {
        int pa = a.getPriority() != null ? a.getPriority() : 0;
        int pb = b.getPriority() != null ? b.getPriority() : 0;
        if (pa != pb) {
            return Integer.compare(pa, pb);
        }
        long ia = a.getId() != null ? a.getId() : Long.MAX_VALUE;
        long ib = b.getId() != null ? b.getId() : Long.MAX_VALUE;
        return Long.compare(ib, ia);
    }

    /**
     * 适用日是否匹配
     *
     * @param dayType 规则日类型
     * @param dow     星期
     * @return 是否匹配
     */
    private boolean matchDayType(String dayType, DayOfWeek dow) {
        if (StrUtil.isBlank(dayType) || PriceRuleDayTypeEnum.ALL.getType().equals(dayType)) {
            return true;
        }
        boolean weekend = dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY;
        if (PriceRuleDayTypeEnum.WEEKEND.getType().equals(dayType)) {
            return weekend;
        }
        if (PriceRuleDayTypeEnum.WEEKDAY.getType().equals(dayType)) {
            return !weekend;
        }
        return true;
    }

    /**
     * 规则时刻窗口是否覆盖时段
     *
     * @param rule      规则
     * @param slotStart 时段开始
     * @param slotEnd   时段结束
     * @return 是否覆盖
     */
    private boolean matchTimeRange(RoomPriceRuleDO rule, LocalTime slotStart, LocalTime slotEnd) {
        LocalTime ruleStart = rule.getStartTime();
        LocalTime ruleEnd = rule.getEndTime();
        if (ruleStart == null && ruleEnd == null) {
            return true;
        }
        if (ruleStart != null && slotStart.isBefore(ruleStart)) {
            return false;
        }
        if (ruleEnd != null && slotEnd.isAfter(ruleEnd)) {
            return false;
        }
        return true;
    }

    /**
     * 解析 HH:mm 或 HH:mm:ss
     *
     * @param text 时刻
     * @return LocalTime，空则 null
     */
    static LocalTime parseTime(String text) {
        if (StrUtil.isBlank(text)) {
            return null;
        }
        String trimmed = text.trim();
        try {
            if (trimmed.length() <= 5) {
                return LocalTime.parse(trimmed, TIME_FMT_SHORT);
            }
            return LocalTime.parse(trimmed, TIME_FMT);
        } catch (DateTimeParseException ex) {
            try {
                return LocalTime.parse(trimmed);
            } catch (DateTimeParseException ignored) {
                return null;
            }
        }
    }

    /**
     * 格式化时刻为 HH:mm:ss
     *
     * @param time 时刻
     * @return 字符串
     */
    static String formatTime(LocalTime time) {
        return time == null ? null : TIME_FMT.format(time);
    }

}
