package cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Schema(description = "管理后台 - 大乐透 JSON 导入 Response VO")
@Data
@Builder
public class DltDrawImportRespVO {

    @Schema(description = "总记录数", example = "2894")
    private Integer totalCount;

    @Schema(description = "新增期数", example = "2800")
    private Integer createCount;

    @Schema(description = "更新期数", example = "94")
    private Integer updateCount;

    @Schema(description = "失败期数", example = "0")
    private Integer failureCount;

    @Schema(description = "耗时（毫秒）", example = "12500")
    private Long durationMs;

    @Schema(description = "失败明细，key 为期号，value 为失败原因（单条失败不影响同批其他期）")
    @Builder.Default
    private Map<String, String> failureDrawNums = new LinkedHashMap<>();

}
