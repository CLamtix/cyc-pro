package cn.iocoder.yudao.module.booking.service.order;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.booking.dal.dataobject.room.RoomPriceRuleDO;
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
 * 订单算价：按时段切 slot 累加价格规则；会员折扣/积分抵扣本批为 0
 */
@Component
public class OrderPriceCalculator {

    @Resource
    private RoomPriceService roomPriceService;

    /**
     * 计算应付、实付、押金
     *
     * @param roomId  房间编号
     * @param startAt 开始
     * @param endAt   结束
     * @return 价格结果
     */
    public PriceResult calculate(Long roomId, LocalDateTime startAt, LocalDateTime endAt) {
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
        // 2. 按 slot 累加
        int amountFen = 0;
        int depositFen = 0;
        LocalDateTime cursor = startAt;
        while (cursor.isBefore(endAt)) {
            LocalDateTime slotEnd = cursor.plusMinutes(slotMinutes);
            int fen = roomPriceService.matchPriceFen(rules, cursor, slotEnd);
            if (fen <= 0) {
                throw exception(SLOT_NOT_AVAILABLE);
            }
            amountFen += fen;
            Integer slotDeposit = matchDepositFen(rules, cursor, slotEnd);
            if (slotDeposit != null && slotDeposit > depositFen) {
                depositFen = slotDeposit;
            }
            cursor = slotEnd;
        }
        // 3. 本批不计算会员折扣与积分
        PriceResult result = new PriceResult();
        result.setAmountFen(amountFen);
        result.setDiscountFen(0);
        result.setPointDeductFen(0);
        result.setPayAmountFen(amountFen);
        result.setDepositFen(depositFen);
        return result;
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
