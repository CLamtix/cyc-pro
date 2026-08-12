package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 企业会员状态
 */
@Getter
@AllArgsConstructor
public enum MemberStatusEnum {

    ENABLE("ENABLE", "正常"),
    DISABLE("DISABLE", "停用");

    private final String status;
    private final String name;

}
