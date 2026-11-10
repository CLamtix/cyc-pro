package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 积分流水业务类型
 */
@Getter
@AllArgsConstructor
public enum PointBizTypeEnum {

    ORDER_REWARD("ORDER_REWARD", "消费赠送"),
    DEDUCT("DEDUCT", "下单抵扣"),
    DEDUCT_ROLLBACK("DEDUCT_ROLLBACK", "关单回滚抵扣"),
    ADJUST("ADJUST", "人工调账"),
    EXCHANGE("EXCHANGE", "兑换");

    private final String type;
    private final String name;

}
