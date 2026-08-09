package cn.iocoder.yudao.module.booking.controller.app.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * C 端 - 登录 Response VO
 */
@Schema(description = "C 端 - 登录 Response VO")
@Data
public class AppAuthLoginRespVO {

    @Schema(description = "访问令牌")
    private String token;

    @Schema(description = "刷新令牌")
    private String refreshToken;

    @Schema(description = "过期秒数", example = "604800")
    private Long expiresIn;

    @Schema(description = "用户信息")
    private UserInfo user;

    @Schema(description = "用户信息")
    @Data
    public static class UserInfo {
        @Schema(description = "用户编号")
        private Long id;
        @Schema(description = "昵称")
        private String nickname;
        @Schema(description = "头像")
        private String avatar;
        @Schema(description = "脱敏手机号")
        private String mobileMasked;
    }

}
