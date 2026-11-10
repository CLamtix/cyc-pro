package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 退款单状态
 */
@Getter
@AllArgsConstructor
public enum RefundStatusEnum {

    INIT("INIT", "处理中"),
    SUCCESS("SUCCESS", "成功"),
    FAIL("FAIL", "失败");

    private final String status;
    private final String name;

}
