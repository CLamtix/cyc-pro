package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 设备在线状态
 */
@Getter
@AllArgsConstructor
public enum IotOnlineStatusEnum {

    ONLINE("ONLINE", "在线"),
    OFFLINE("OFFLINE", "离线");

    private final String status;
    private final String name;

}
