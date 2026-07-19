package cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Schema(description = "管理后台 - 大乐透走势图 Request VO")
@Data
public class DltTrendListReqVO {

    @Schema(description = "展示期数", example = "30")
    @Min(value = 5, message = "展示期数不能小于 5")
    @Max(value = 100, message = "展示期数不能大于 100")
    private Integer limit = 30;

}
