package cn.iocoder.yudao.module.booking.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.booking.dal.dataobject.member.MemberDO;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
import cn.iocoder.yudao.module.booking.service.member.BookingMemberService;
import cn.iocoder.yudao.module.booking.service.room.RoomPriceService;
import jakarta.annotation.Resource;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.booking.enums.ErrorCodeConstants.SLOT_NOT_AVAILABLE;

/**
 * 订单算价：按时段切 slot 累加；会员价优先于等级折扣基点
 */
@Component
public class OrderPriceCalculator {

    private static final int NO_DISCOUNT_BP = 10000;

    @Resource
    private RoomPriceService roomPriceService;
    @Resource
    private BookingMemberService bookingMemberService;

    /**
     * 计算原价（不含会员折扣）
     *
     * @param roomId  房间编号
     * @param startAt 开始
     * @param endAt   结束
     * @return 价格结果
     */
    public PriceResult calculate(Long roomId, LocalDateTime startAt, LocalDateTime endAt) {
        return calculate(roomId, startAt, endAt, null, null);
    }

    /**
     * 计算应付、会员折扣、押金（积分抵扣由 PointService.previewDeduct 叠加）
     *
     * @param roomId     房间编号
     * @param startAt    开始
     * @param endAt      结束
     * @param userId     C 端用户，可空
     * @param merchantId 商户编号（会员按商户），可空
     * @return 价格结果
     */
    public PriceResult calculate(Long roomId, LocalDateTime startAt, LocalDateTime endAt,
                                 Long userId, Long merchantId) {
        // 1. 加载启用规则
        List<RoomPriceRuleDO> rules = roomPriceService.listEnableByRoomIds(Collections.singleton(roomId));
        if (CollUtil.isEmpty(rules)) {
            throw exception(SLOT_NOT_AVAILABLE);
        }
        int slotMinutes = roomPriceService.resolveSlotMinutes(rules);
        long minutes = Duration.between(startAt, endAt).toMinutes();
        if (minutes <= 0 || minutes % slotMinutes != 0) {
            throw exception(SLOT_NOT_AVAILABLE);
        }
        // 2. 会员折扣（按商户）
        MemberDO member = (userId == null || merchantId == null) ? null
                : bookingMemberService.getUsable(merchantId, userId);
        int discountBp = bookingMemberService.resolveDiscountBp(member);
        boolean memberOk = member != null;
        // 3. 按 slot 累加原价与会员价
        int amountFen = 0;
        int memberAmountFen = 0;
        int depositFen = 0;
        LocalDateTime cursor = startAt;
        while (cursor.isBefore(endAt)) {
            LocalDateTime slotEnd = cursor.plusMinutes(slotMinutes);
            RoomPriceRuleDO rule = roomPriceService.matchRule(rules, cursor, slotEnd);
            int listFen = rule != null && rule.getPriceFen() != null ? rule.getPriceFen() : 0;
            if (listFen <= 0) {
                throw exception(SLOT_NOT_AVAILABLE);
            }
            amountFen += listFen;
            memberAmountFen += resolveMemberFen(rule, listFen, memberOk, discountBp);
            Integer slotDeposit = matchDepositFen(rules, cursor, slotEnd);
            if (slotDeposit != null && slotDeposit > depositFen) {
                depositFen = slotDeposit;
            }
            cursor = slotEnd;
        }
        int discountFen = Math.max(amountFen - memberAmountFen, 0);
        PriceResult result = new PriceResult();
        result.setAmountFen(amountFen);
        result.setDiscountFen(discountFen);
        result.setPointDeductFen(0);
        result.setPayAmountFen(amountFen - discountFen);
        result.setDepositFen(depositFen);
        return result;
    }

    /**
     * 会员时段价：规则会员价优先，否则按等级基点
     *
     * @param rule       命中规则
     * @param listFen    原价
     * @param memberOk   是否可用会员
     * @param discountBp 折扣基点
     * @return 会员应付分
     */
    private int resolveMemberFen(RoomPriceRuleDO rule, int listFen, boolean memberOk, int discountBp) {
        if (!memberOk) {
            return listFen;
        }
        if (rule != null && rule.getMemberPriceFen() != null && rule.getMemberPriceFen() > 0) {
            return rule.getMemberPriceFen();
        }
        if (discountBp > 0 && discountBp < NO_DISCOUNT_BP) {
            return (int) ((long) listFen * discountBp / NO_DISCOUNT_BP);
        }
        return listFen;
    }

    /**
     * 匹配时段押金（取命中规则中较大者）
     *
     * @param rules   规则
     * @param startAt 开始
     * @param endAt   结束
     * @return 押金分
     */
    private Integer matchDepositFen(List<RoomPriceRuleDO> rules, LocalDateTime startAt, LocalDateTime endAt) {
        int deposit = 0;
        for (RoomPriceRuleDO rule : rules) {
            if (rule.getDepositFen() == null || rule.getDepositFen() <= 0) {
                continue;
            }
            int fen = roomPriceService.matchPriceFen(Collections.singletonList(rule), startAt, endAt);
            if (fen > 0 && rule.getDepositFen() > deposit) {
                deposit = rule.getDepositFen();
            }
        }
        return deposit;
    }

    /**
     * 算价结果
     */
    @Data
    public static class PriceResult {
        private int amountFen;
        private int discountFen;
        private int pointDeductFen;
        private int payAmountFen;
        private int depositFen;
    }

}
