package cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - 大乐透开奖 Response VO")
@Data
public class DltDrawRespVO {

    @Schema(description = "主键", example = "1")
    private Long id;

    @Schema(description = "期号", example = "26076")
    private String lotteryDrawNum;

    @Schema(description = "开奖日期", example = "2026-07-08")
    private LocalDate lotteryDrawTime;

    @Schema(description = "开奖状态", example = "20")
    private Integer lotteryDrawStatus;

    @Schema(description = "游戏名称", example = "超级大乐透")
    private String lotteryGameName;

    @Schema(description = "销售总额", example = "303115587")
    private BigDecimal totalSaleAmount;

    @Schema(description = "开奖前奖池", example = "814593833.81")
    private BigDecimal poolBalance;

    @Schema(description = "开奖后奖池", example = "804904836.99")
    private BigDecimal poolBalanceAfterdraw;

    @Schema(description = "开奖 PDF 链接")
    private String drawPdfUrl;

    @Schema(description = "自然排序号码（列表默认展示）；出球顺序见详情接口 drawOrderNumbers")
    private DltDrawNumberRespVO naturalSortNumbers;

    @Schema(description = "出球顺序号码")
    private DltDrawNumberRespVO drawOrderNumbers;

    @Schema(description = "奖级明细列表")
    private List<DltPrizeLevelRespVO> prizeLevelList;

}
