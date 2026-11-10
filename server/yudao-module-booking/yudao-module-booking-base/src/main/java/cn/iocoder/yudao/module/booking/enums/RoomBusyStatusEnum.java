package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 房间占用区间状态
 */
@Getter
@AllArgsConstructor
public enum RoomBusyStatusEnum {

    HOLD("HOLD", "预占"),
    CONFIRMED("CONFIRMED", "已确认"),
    RELEASED("RELEASED", "已释放");

    private final String status;
    private final String name;

}
