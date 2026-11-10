package cn.iocoder.yudao.module.booking.admin.controller.job.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "管理后台 - 定时任务类型 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledJobTypeRespVO {

    @Schema(description = "类型编码", example = "ORDER_TIMEOUT_CLOSE")
    private String type;

    @Schema(description = "类型名称", example = "超时未支付关单")
    private String name;

}
