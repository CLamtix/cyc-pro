package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 客服会话状态
 */
@Getter
@AllArgsConstructor
public enum CsSessionStatusEnum {

    OPEN("OPEN", "进行中"),
    CLOSED("CLOSED", "已关闭");

    private final String status;
    private final String name;

}
