package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 预约订单状态
 */
@Getter
@AllArgsConstructor
public enum OrderStatusEnum {

    CREATED("CREATED", "待支付"),
    PAID("PAID", "已支付"),
    IN_USE("IN_USE", "使用中"),
    COMPLETED("COMPLETED", "已完成"),
    CANCELLED("CANCELLED", "已取消"),
    CLOSED("CLOSED", "已关闭");

    private final String status;
    private final String name;

}
