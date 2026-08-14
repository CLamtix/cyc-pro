package cn.iocoder.yudao.module.booking.controller.admin.ops.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 运营端 - 租户 booking 状态分页 Request VO
 */
@Schema(description = "运营端 - 租户 booking 状态分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OpsTenantPageReqVO extends PageParam {

    @Schema(description = "企业名称，模糊", example = "星火")
    private String name;

    @Schema(description = "小程序入口 code", example = "abc123")
    private String tenantCode;

    @Schema(description = "开业状态 DRAFT/OPEN/CLOSED", example = "OPEN")
    private String bookingStatus;

}
