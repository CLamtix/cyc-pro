package cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 大乐透走势图行 Response VO")
@Data
public class DltTrendRowRespVO {

    @Schema(description = "期号", example = "26048")
    private String lotteryDrawNum;

    @Schema(description = "开奖日期", example = "2026-03-08")
    private String lotteryDrawTime;

    @Schema(description = "红球号码")
    private List<Integer> redNumbers;

    @Schema(description = "蓝球号码")
    private List<Integer> blueNumbers;

}
