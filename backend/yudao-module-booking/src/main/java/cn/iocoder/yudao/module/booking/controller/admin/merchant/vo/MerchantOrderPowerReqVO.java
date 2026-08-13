package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端 - 代客开闸/关闸 Request VO
 */
@Schema(description = "管理端 - 代客开闸/关闸 Request VO")
@Data
public class MerchantOrderPowerReqVO {

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "订单编号不能为空")
    private Long orderId;

    @Schema(description = "原因", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "原因不能为空")
    @Size(max = 256)
    private String reason;

}
