package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 设备网关类型
 */
@Getter
@AllArgsConstructor
public enum IotGatewayTypeEnum {

    MQTT("MQTT", "MQTT"),
    HTTP("HTTP", "HTTP");

    private final String type;
    private final String name;

}
