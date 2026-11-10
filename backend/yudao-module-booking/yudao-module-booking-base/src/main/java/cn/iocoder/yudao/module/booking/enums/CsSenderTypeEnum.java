package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 客服消息发送方
 */
@Getter
@AllArgsConstructor
public enum CsSenderTypeEnum {

    USER("USER", "用户"),
    STAFF("STAFF", "客服"),
    SYSTEM("SYSTEM", "系统");

    private final String type;
    private final String name;

}
