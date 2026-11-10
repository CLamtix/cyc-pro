package cn.iocoder.yudao.module.booking.admin.controller.ops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 运营端 - 跨租户订单巡检 Response VO（手机已脱敏）
 */
@Schema(description = "运营端 - 跨租户订单巡检 Response VO")
@Data
public class OpsOrderRespVO {

    @Schema(description = "订单编号")
    private Long id;
    @Schema(description = "业务单号")
    private String orderNo;
    @Schema(description = "租户编号")
    private Long tenantId;
    @Schema(description = "企业名称")
    private String tenantName;
    @Schema(description = "企业 code")
    private String tenantCode;
    @Schema(description = "房间名称")
    private String roomName;
    @Schema(description = "开始时间")
    private String startAt;
    @Schema(description = "结束时间")
    private String endAt;
    @Schema(description = "实付（分）")
    private Integer payAmountFen;
    @Schema(description = "订单状态")
    private String status;
    @Schema(description = "支付状态")
    private String payStatus;
    @Schema(description = "电闸状态")
    private String powerStatus;
    @Schema(description = "脱敏手机")
    private String mobileMasked;
    @Schema(description = "创建时间")
    private String createTime;

}
