package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端 - 指令记录 Response VO
 */
@Schema(description = "管理端 - 指令记录 Response VO")
@Data
public class MerchantIotCommandRespVO {

    @Schema(description = "编号")
    private Long id;
    @Schema(description = "设备编号")
    private Long deviceId;
    @Schema(description = "房间编号")
    private Long roomId;
    @Schema(description = "订单编号")
    private Long orderId;
    @Schema(description = "指令")
    private String command;
    @Schema(description = "请求标识")
    private String requestId;
    @Schema(description = "状态")
    private String status;
    @Schema(description = "重试次数")
    private Integer retryCount;
    @Schema(description = "完成时间")
    private String finishedAt;
    @Schema(description = "创建时间")
    private String createTime;

}
