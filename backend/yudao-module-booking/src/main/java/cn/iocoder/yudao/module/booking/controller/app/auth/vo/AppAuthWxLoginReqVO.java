package cn.iocoder.yudao.module.booking.controller.app.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * C 端 - 微信小程序登录 Request VO
 */
@Schema(description = "C 端 - 微信小程序登录 Request VO")
@Data
public class AppAuthWxLoginReqVO {

    @Schema(description = "微信 login code", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "code 不能为空")
    private String code;

    @Schema(description = "企业 code（可选，传入则静默开会员）", example = "abc123")
    private String tenantCode;

    @Schema(description = "state，默认 default")
    private String state;

}
