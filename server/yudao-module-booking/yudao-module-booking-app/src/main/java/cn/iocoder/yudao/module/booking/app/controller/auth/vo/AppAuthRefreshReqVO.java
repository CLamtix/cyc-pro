package cn.iocoder.yudao.module.booking.app.controller.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * C 端 - 刷新 Token Request VO
 */
@Schema(description = "C 端 - 刷新 Token Request VO")
@Data
public class AppAuthRefreshReqVO {

    @Schema(description = "刷新令牌", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "refreshToken 不能为空")
    private String refreshToken;

}
