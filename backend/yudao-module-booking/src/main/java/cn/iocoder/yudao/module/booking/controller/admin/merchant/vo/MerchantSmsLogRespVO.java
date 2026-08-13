package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端 - 本企业短信记录 Response VO
 */
@Schema(description = "管理端 - 本企业短信记录 Response VO")
@Data
public class MerchantSmsLogRespVO {

    @Schema(description = "日志编号")
    private Long id;
    @Schema(description = "脱敏手机")
    private String mobileMasked;
    @Schema(description = "C 端用户编号")
    private Long userId;
    @Schema(description = "模板编码")
    private String templateCode;
    @Schema(description = "短信内容")
    private String templateContent;
    @Schema(description = "发送状态")
    private Integer sendStatus;
    @Schema(description = "发送时间")
    private LocalDateTime sendTime;
    @Schema(description = "接收状态")
    private Integer receiveStatus;
    @Schema(description = "接收时间")
    private LocalDateTime receiveTime;
    @Schema(description = "失败原因")
    private String apiSendMsg;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
