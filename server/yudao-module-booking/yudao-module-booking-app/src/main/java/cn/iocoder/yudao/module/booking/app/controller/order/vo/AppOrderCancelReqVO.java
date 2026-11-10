package cn.iocoder.yudao.module.booking.app.controller.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * C 端 - 取消订单 Request VO
 */
@Schema(description = "C 端 - 取消订单 Request VO")
@Data
public class AppOrderCancelReqVO {

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "订单编号不能为空")
    private Long id;

    @Schema(description = "取消原因")
    private String reason;

}
