package cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 大乐透开奖号码 Response VO")
@Data
public class DltDrawNumberRespVO {

    @Schema(description = "红球 1", example = "15")
    private Integer red1;

    @Schema(description = "红球 2", example = "20")
    private Integer red2;

    @Schema(description = "红球 3", example = "27")
    private Integer red3;

    @Schema(description = "红球 4", example = "28")
    private Integer red4;

    @Schema(description = "红球 5", example = "35")
    private Integer red5;

    @Schema(description = "蓝球 1", example = "2")
    private Integer blue1;

    @Schema(description = "蓝球 2", example = "11")
    private Integer blue2;

}
