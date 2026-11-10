package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单电闸状态
 */
@Getter
@AllArgsConstructor
public enum OrderPowerStatusEnum {

    UNKNOWN("UNKNOWN", "未知"),
    ON("ON", "已通电"),
    OFF("OFF", "已断电");

    private final String status;
    private final String name;

}
