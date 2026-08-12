package cn.iocoder.yudao.module.booking.controller.app.iot.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 设备心跳 Request VO
 */
@Schema(description = "设备心跳 Request VO")
@Data
public class IotHeartbeatReqVO {

    @Schema(description = "设备序列号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "deviceSn 不能为空")
    private String deviceSn;

    @Schema(description = "是否在线，默认 true")
    private Boolean online;

}
