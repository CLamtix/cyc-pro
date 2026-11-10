package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 价格规则类型
 */
@Getter
@AllArgsConstructor
public enum PriceRuleTypeEnum {

    HOURLY("HOURLY", "按小时"),
    SLOT("SLOT", "按时段"),
    PACKAGE("PACKAGE", "套餐");

    private final String type;
    private final String name;

}
