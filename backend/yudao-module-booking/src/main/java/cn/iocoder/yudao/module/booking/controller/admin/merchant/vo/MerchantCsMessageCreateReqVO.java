package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端 - 客服回复 Request VO
 */
@Schema(description = "管理端 - 客服回复 Request VO")
@Data
public class MerchantCsMessageCreateReqVO {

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
