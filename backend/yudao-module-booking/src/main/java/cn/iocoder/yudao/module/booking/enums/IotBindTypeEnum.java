package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 房间设备绑定类型
 */
@Getter
@AllArgsConstructor
public enum IotBindTypeEnum {

    POWER("POWER", "电闸");

    private final String type;
    private final String name;

}
