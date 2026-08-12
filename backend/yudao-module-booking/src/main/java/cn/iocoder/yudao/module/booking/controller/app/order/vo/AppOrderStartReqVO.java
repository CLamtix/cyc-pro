package cn.iocoder.yudao.module.booking.controller.app.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * C 端 - 开始使用/开闸 Request VO
 */
@Schema(description = "C 端 - 开始使用/开闸 Request VO")
@Data
public class AppOrderStartReqVO {

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "订单编号不能为空")
    private Long orderId;

}
