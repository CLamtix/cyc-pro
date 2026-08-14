package cn.iocoder.yudao.module.booking.controller.app.payment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * C 端 - mock 支付确认 Request VO（仅 booking.wx-pay.mock=true）
 */
@Schema(description = "C 端 - mock 支付确认 Request VO")
@Data
public class AppPaymentMockConfirmReqVO {

    @Schema(description = "订单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10001")
    @NotNull(message = "订单编号不能为空")
    private Long orderId;

}
