package cn.iocoder.yudao.module.booking.admin.controller.job.vo;

import cn.iocoder.yudao.module.booking.enums.job.ScheduledJobTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 手动触发定时任务 Request VO")
@Data
public class ScheduledJobTriggerReqVO {

    @Schema(description = "任务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "ORDER_TIMEOUT_CLOSE")
    @NotNull(message = "任务类型不能为空")
    private ScheduledJobTypeEnum jobType;

}
