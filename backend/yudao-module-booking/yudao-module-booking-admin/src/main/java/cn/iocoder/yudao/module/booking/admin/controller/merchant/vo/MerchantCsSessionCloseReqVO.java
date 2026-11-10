package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端 - 关闭客服会话 Request VO
 */
@Schema(description = "管理端 - 关闭客服会话 Request VO")
@Data
public class MerchantCsSessionCloseReqVO {

    @Schema(description = "会话编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "会话编号不能为空")
    private Long sessionId;

}
