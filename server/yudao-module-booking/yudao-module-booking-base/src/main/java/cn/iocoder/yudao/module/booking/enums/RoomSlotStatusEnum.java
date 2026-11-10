package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 可预约时段状态（availability 返回）
 */
@Getter
@AllArgsConstructor
public enum RoomSlotStatusEnum {

    OPEN("OPEN", "可约"),
    SOLD("SOLD", "已占用"),
    CLOSED("CLOSED", "不可约");

    private final String status;
    private final String name;

}
