package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 价格规则启用状态
 */
@Getter
@AllArgsConstructor
public enum PriceRuleStatusEnum {

    ENABLE("ENABLE", "启用"),
    DISABLE("DISABLE", "停用");

    private final String status;
    private final String name;

}
