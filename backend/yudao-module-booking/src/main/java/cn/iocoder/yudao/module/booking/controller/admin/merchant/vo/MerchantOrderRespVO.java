package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端 - 企业订单 Response VO（只读）
 */
@Schema(description = "管理端 - 企业订单 Response VO")
@Data
public class MerchantOrderRespVO {

    @Schema(description = "订单编号")
    private Long id;
    @Schema(description = "业务单号")
    private String orderNo;
    @Schema(description = "用户编号")
    private Long userId;
    @Schema(description = "房间编号")
    private Long roomId;
    @Schema(description = "房间名称")
    private String roomName;
    @Schema(description = "开始时间 ISO-8601 +08:00")
    private String startAt;
    @Schema(description = "结束时间 ISO-8601 +08:00")
    private String endAt;
    @Schema(description = "应付（分）")
    private Integer amountFen;
    @Schema(description = "优惠（分）")
    private Integer discountFen;
    @Schema(description = "积分抵扣金额（分）")
    private Integer pointDeductFen;
    @Schema(description = "实付（分）")
    private Integer payAmountFen;
    @Schema(description = "押金（分）")
    private Integer depositFen;
    @Schema(description = "订单状态")
    private String status;
    @Schema(description = "支付状态")
    private String payStatus;
    @Schema(description = "电闸状态")
    private String powerStatus;
    @Schema(description = "联系手机")
    private String contactMobile;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "支付截止时间")
    private String payExpireAt;
    @Schema(description = "支付时间")
    private String paidAt;
    @Schema(description = "取消时间")
    private String cancelAt;
    @Schema(description = "取消原因")
    private String cancelReason;
    @Schema(description = "创建时间")
    private String createTime;

}
