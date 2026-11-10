package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 商户 / 店铺经营状态（店铺 booking_status、商户 status 共用）
 */
@Getter
@AllArgsConstructor
public enum BookingStatusEnum {

    DRAFT("DRAFT", "草稿/未开业"),
    OPEN("OPEN", "已开业"),
    CLOSED("CLOSED", "已歇业"),
    CANCELLED("CANCELLED", "已注销");

    private final String status;
    private final String name;

}
