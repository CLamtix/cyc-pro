package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端 - 房间绑定设备 Request VO
 */
@Schema(description = "管理端 - 房间绑定设备 Request VO")
@Data
public class MerchantRoomBindDeviceReqVO {

    @Schema(description = "房间编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "房间编号不能为空")
    private Long roomId;

    @Schema(description = "设备编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "设备编号不能为空")
    private Long deviceId;

}
