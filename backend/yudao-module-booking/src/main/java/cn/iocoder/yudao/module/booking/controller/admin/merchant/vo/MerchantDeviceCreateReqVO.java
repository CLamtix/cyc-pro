package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端 - 登记设备 Request VO
 */
@Schema(description = "管理端 - 登记设备 Request VO")
@Data
public class MerchantDeviceCreateReqVO {

    @Schema(description = "店铺编号（登记设备归属店；不传则挂商户首店）", example = "1")
    private Long shopId;

    @Schema(description = "设备序列号", requiredMode = Schema.RequiredMode.REQUIRED, example = "SN-001")
    @NotBlank(message = "设备序列号不能为空")
    @Size(max = 64)
    private String deviceSn;

    @Schema(description = "设备名称", example = "阳光房电闸")
    @Size(max = 64)
    private String deviceName;

    @Schema(description = "网关类型 MQTT/HTTP", example = "HTTP")
    @Size(max = 16)
    private String gatewayType;

}
