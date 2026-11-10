package cn.iocoder.yudao.module.booking.app.controller.cs.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * C 端 - 发送客服消息 Request VO
 */
@Schema(description = "C 端 - 发送客服消息 Request VO")
@Data
public class AppCsMessageCreateReqVO {

    @Schema(description = "店铺 code（优先）", example = "s1a2b3c4")
    private String shopCode;

    @Schema(description = "兼容旧企业码，可与 X-Tenant-Code 二选一", example = "abc123")
    private String tenantCode;

    @Schema(description = "会话编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "会话编号不能为空")
    private Long sessionId;

    @Schema(description = "TEXT/IMAGE", example = "TEXT")
    private String msgType;

    @Schema(description = "文本或图片 URL", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "消息内容不能为空")
    @Size(max = 2000, message = "消息内容过长")
    private String content;

}
