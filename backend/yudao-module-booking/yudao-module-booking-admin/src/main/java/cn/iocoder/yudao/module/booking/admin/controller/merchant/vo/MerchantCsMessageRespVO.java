package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端 - 客服消息 Response VO
 */
@Schema(description = "管理端 - 客服消息 Response VO")
@Data
public class MerchantCsMessageRespVO {

    @Schema(description = "消息编号")
    private Long id;

    @Schema(description = "会话编号")
    private Long sessionId;

    @Schema(description = "USER/STAFF/SYSTEM")
    private String senderType;

    @Schema(description = "发送人编号")
    private Long senderId;

    @Schema(description = "TEXT/IMAGE")
    private String msgType;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
