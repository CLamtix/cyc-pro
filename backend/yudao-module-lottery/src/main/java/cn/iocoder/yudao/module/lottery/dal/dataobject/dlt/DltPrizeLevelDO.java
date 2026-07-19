package cn.iocoder.yudao.module.lottery.dal.dataobject.dlt;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 大乐透奖级明细 DO，对应 JSON {@code prizeLevelList} 中的单项。
 */
@TableName("dlt_prize_level")
@KeySequence("dlt_prize_level_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class DltPrizeLevelDO extends TenantBaseDO {

    /**
     * 主键
     */
    private Long id;
    /**
     * 开奖主表 ID
     */
    private Long drawId;
    /**
     * 奖级名称
     */
    private String prizeLevel;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 奖级分组编码，对应 JSON 字段 {@code group}
     */
    private String groupCode;
    /**
     * 奖项类型
     */
    private Integer awardType;
    /**
     * 中奖注数
     */
    private Long stakeCount;
    /**
     * 单注奖金；优先取 {@code stakeAmountFormat} 数值，无追加奖时源数据为 {@code "---"}
     */
    private BigDecimal stakeAmount;
    /** 源 JSON 原始金额字符串，含千分位或占位符 */
    private String stakeAmountFormat;
    /**
     * 总奖金，对应 JSON {@code totalPrizeamount}（源字段拼写保留）
     */
    private BigDecimal totalPrizeAmount;
    /**
     * 中奖条件
     */
    private String lotteryCondition;

}
