package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 企业 booking 开业状态
 */
@Getter
@AllArgsConstructor
public enum BookingStatusEnum {

    DRAFT("DRAFT", "草稿/未开业"),
    OPEN("OPEN", "已开业"),
    CLOSED("CLOSED", "已歇业");

    private final String status;
    private final String name;

}
