package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端 - 开业 Response VO
 */
@Schema(description = "管理端 - 开业 Response VO")
@Data
public class MerchantTenantOpenRespVO {

    @Schema(description = "小程序入口 code", example = "abc123")
    private String tenantCode;

    @Schema(description = "小程序路径", example = "pages/tenant/home?code=abc123")
    private String miniProgramPath;

    @Schema(description = "开业时间")
    private LocalDateTime openedAt;

}
