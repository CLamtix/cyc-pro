package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 物联网指令类型
 */
@Getter
@AllArgsConstructor
public enum IotCommandEnum {

    POWER_ON("POWER_ON", "开闸"),
    POWER_OFF("POWER_OFF", "关闸"),
    QUERY("QUERY", "查询");

    private final String command;
    private final String name;

}
