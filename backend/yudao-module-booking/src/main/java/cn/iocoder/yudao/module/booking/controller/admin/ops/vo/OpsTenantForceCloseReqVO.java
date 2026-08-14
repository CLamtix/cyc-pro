package cn.iocoder.yudao.module.booking.controller.admin.ops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 运营端 - 强制歇业 Request VO
 */
@Schema(description = "运营端 - 强制歇业 Request VO")
@Data
public class OpsTenantForceCloseReqVO {

    @Schema(description = "租户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "租户编号不能为空")
    private Long tenantId;

}
