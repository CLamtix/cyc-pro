package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 物联网指令状态
 */
@Getter
@AllArgsConstructor
public enum IotCommandStatusEnum {

    PENDING("PENDING", "待下发"),
    SENT("SENT", "已下发"),
    ACK_OK("ACK_OK", "设备确认成功"),
    ACK_FAIL("ACK_FAIL", "设备确认失败"),
    TIMEOUT("TIMEOUT", "超时");

    private final String status;
    private final String name;

}
