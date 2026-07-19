package cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Schema(description = "管理后台 - 大乐透号码带出统计 Response VO")
@Data
public class DltNumberCarryStatRespVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "主号码", example = "1")
    private Integer mainNumber;

    @Schema(description = "分区类型：red / blue", example = "red")
    private String zoneType;

    @Schema(description = "带出号码次数")
    private Map<String, Integer> carryCountJson;

    @Schema(description = "按次数降序排列的带出号码")
    private List<CarryItem> carrySortedJson;

    @Schema(description = "带出号码项")
    @Data
    public static class CarryItem {

        @Schema(description = "号码", example = "6")
        private Integer number;

        @Schema(description = "带出次数", example = "120")
        private Integer count;

    }

}
