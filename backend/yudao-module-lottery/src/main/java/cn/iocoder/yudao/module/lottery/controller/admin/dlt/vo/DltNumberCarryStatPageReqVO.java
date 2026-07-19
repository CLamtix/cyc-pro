package cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 大乐透号码带出统计分页 Request VO")
@Data
public class DltNumberCarryStatPageReqVO extends cn.iocoder.yudao.framework.common.pojo.PageParam {

    @Schema(description = "主号码", example = "1")
    private Integer mainNumber;

    @Schema(description = "分区类型：red / blue", example = "red")
    private String zoneType;

}
