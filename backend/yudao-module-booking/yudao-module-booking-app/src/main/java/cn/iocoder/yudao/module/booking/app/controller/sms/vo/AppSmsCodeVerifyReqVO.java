package cn.iocoder.yudao.module.booking.app.controller.sms.vo;

import cn.iocoder.yudao.framework.common.validation.Mobile;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * C 端 - 校验短信验证码 Request VO
 */
@Schema(description = "C 端 - 校验短信验证码 Request VO")
@Data
public class AppSmsCodeVerifyReqVO {

    @Schema(description = "手机号", requiredMode = Schema.RequiredMode.REQUIRED, example = "13800138000")
    @NotEmpty(message = "手机号不能为空")
    @Mobile
    private String mobile;

    @Schema(description = "场景，LOGIN", example = "LOGIN")
    private String scene;

    @Schema(description = "验证码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1234")
    @NotEmpty(message = "验证码不能为空")
    private String code;

}
