package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付单状态
 */
@Getter
@AllArgsConstructor
public enum PaymentStatusEnum {

    INIT("INIT", "待支付"),
    SUCCESS("SUCCESS", "成功"),
    FAIL("FAIL", "失败"),
    CLOSED("CLOSED", "已关闭");

    private final String status;
    private final String name;

}
