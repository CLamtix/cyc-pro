package cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Schema(description = "管理后台 - 大乐透奖级明细 Response VO")
@Data
public class DltPrizeLevelRespVO {

    @Schema(description = "奖级名称", example = "一等奖")
    private String prizeLevel;

    @Schema(description = "排序", example = "101")
    private Integer sort;

    @Schema(description = "奖级分组编码", example = "101")
    private String groupCode;

    @Schema(description = "中奖注数", example = "4")
    private Long stakeCount;

    @Schema(description = "单注奖金", example = "10000000")
    private BigDecimal stakeAmount;

    @Schema(description = "总奖金", example = "40000000")
    private BigDecimal totalPrizeAmount;

    @Schema(description = "中奖条件")
    private String lotteryCondition;

}
