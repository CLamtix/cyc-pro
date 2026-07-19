package cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Schema(description = "管理后台 - 大乐透号码带出统计计算 Response VO")
@Data
@Builder
public class DltNumberCarryStatComputeRespVO {

    @Schema(description = "参与统计的相邻期数对数", example = "2800")
    private Integer pairCount;

    @Schema(description = "写入统计表的行数", example = "47")
    private Integer rowCount;

    @Schema(description = "耗时（毫秒）", example = "320")
    private Long durationMs;

}
