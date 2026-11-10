package cn.iocoder.yudao.module.booking.app.controller.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * C 端 - 创建订单 Response VO
 */
@Schema(description = "C 端 - 创建订单 Response VO")
@Data
public class AppOrderCreateRespVO {

    @Schema(description = "订单编号", example = "10001")
    private Long orderId;
    @Schema(description = "业务单号", example = "RB202607250001")
    private String orderNo;
    @Schema(description = "应付（分）", example = "6000")
    private Integer amountFen;
    @Schema(description = "优惠（分）", example = "0")
    private Integer discountFen;
    @Schema(description = "积分抵扣金额（分）", example = "0")
    private Integer pointDeductFen;
    @Schema(description = "实付（分）", example = "6000")
    private Integer payAmountFen;
    @Schema(description = "状态", example = "CREATED")
    private String status;
    @Schema(description = "支付截止时间 ISO-8601 +08:00")
    private String payExpireAt;

}
