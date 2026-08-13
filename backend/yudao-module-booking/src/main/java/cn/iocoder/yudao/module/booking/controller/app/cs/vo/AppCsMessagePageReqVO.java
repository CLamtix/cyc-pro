package cn.iocoder.yudao.module.booking.controller.app.cs.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * C 端 - 客服消息分页 Request VO
 */
@Schema(description = "C 端 - 客服消息分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AppCsMessagePageReqVO extends PageParam {

    @Schema(description = "企业 code，可与 X-Tenant-Code 二选一", example = "abc123")
    private String tenantCode;

    @Schema(description = "会话编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "会话编号不能为空")
    private Long sessionId;

}
