package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端 - 运维下发指令 Request VO
 */
@Schema(description = "管理端 - 运维下发指令 Request VO")
@Data
public class MerchantDeviceCommandReqVO {

    @Schema(description = "设备编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "设备编号不能为空")
    private Long deviceId;

    @Schema(description = "指令 POWER_ON/POWER_OFF/QUERY", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "指令不能为空")
    @Size(max = 32)
    private String command;

    @Schema(description = "原因")
    @Size(max = 256)
    private String reason;

}
