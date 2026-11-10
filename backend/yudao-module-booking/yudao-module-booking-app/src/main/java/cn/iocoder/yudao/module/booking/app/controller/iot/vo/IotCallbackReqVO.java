package cn.iocoder.yudao.module.booking.app.controller.iot.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 设备回执 Request VO
 */
@Schema(description = "设备回执 Request VO")
@Data
public class IotCallbackReqVO {

    @Schema(description = "请求唯一标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "requestId 不能为空")
    private String requestId;

    @Schema(description = "是否成功")
    private Boolean ok;

    @Schema(description = "设备响应载荷")
    private String payload;

}
