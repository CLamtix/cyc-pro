package cn.iocoder.yudao.module.lottery.enums.dlt;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 大乐透号码排序类型。
 * <p>
 * 体彩 API 每期返回两组号码，分别存入 {@code dlt_draw_number} 的两条记录：
 * <ul>
 *   <li>{@link #NATURAL_SORT} ← JSON {@code lotteryDrawResult}（红球升序 + 蓝球升序，列表页默认展示）</li>
 *   <li>{@link #DRAW_ORDER} ← JSON {@code lotteryUnsortDrawresult}（摇奖机实际出球顺序，仅详情展示）</li>
 * </ul>
 */
@Getter
@AllArgsConstructor
public enum DltNumberSortTypeEnum {

    /** 出球顺序，对应 lotteryUnsortDrawresult */
    DRAW_ORDER("draw_order", "出球顺序"),
    /** 自然排序，对应 lotteryDrawResult */
    NATURAL_SORT("natural_sort", "自然排序");

    private final String type;
    private final String name;

}
