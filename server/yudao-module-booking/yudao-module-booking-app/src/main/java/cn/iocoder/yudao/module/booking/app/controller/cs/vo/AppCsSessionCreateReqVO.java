package cn.iocoder.yudao.module.booking.app.controller.cs.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * C 端 - 创建/获取客服会话 Request VO
 */
@Schema(description = "C 端 - 创建客服会话 Request VO")
@Data
public class AppCsSessionCreateReqVO {

    @Schema(description = "店铺入口码（优先）", example = "s1a2b3c4")
    private String shopCode;

    @Schema(description = "兼容旧企业码，可与 X-Tenant-Code 二选一", example = "abc123")
    private String tenantCode;

}
