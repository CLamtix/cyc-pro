package cn.iocoder.yudao.module.booking.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 价格规则适用日类型
 */
@Getter
@AllArgsConstructor
public enum PriceRuleDayTypeEnum {

    ALL("ALL", "全部"),
    WEEKDAY("WEEKDAY", "工作日"),
    WEEKEND("WEEKEND", "周末");

    private final String type;
    private final String name;

}
