package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单支付状态
 */
@Getter
@AllArgsConstructor
public enum OrderPayStatusEnum {

    UNPAID("UNPAID", "未支付"),
    PAID("PAID", "已支付"),
    REFUNDING("REFUNDING", "退款中"),
    REFUNDED("REFUNDED", "已退款");

    private final String status;
    private final String name;

}
