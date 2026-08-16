package cn.iocoder.yudao.module.booking.controller.app.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * C 端 - 创建订单 Request VO
 */
@Schema(description = "C 端 - 创建订单 Request VO")
@Data
public class AppOrderCreateReqVO {

    @Schema(description = "店铺入口码（优先）", example = "s1a2b3c4")
    private String shopCode;

    @Schema(description = "兼容旧企业码；与 shopCode 二选一", example = "abc123")
    private String tenantCode;

    @Schema(description = "房间编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "房间编号不能为空")
    private Long roomId;

    @Schema(description = "开始时间 ISO-8601 +08:00", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "2026-07-25T14:00:00+08:00")
    @NotEmpty(message = "开始时间不能为空")
    private String startAt;

    @Schema(description = "结束时间 ISO-8601 +08:00", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "2026-07-25T16:00:00+08:00")
    @NotEmpty(message = "结束时间不能为空")
    private String endAt;

    @Schema(description = "积分抵扣数量", example = "100")
    private Integer pointDeduct;

    @Schema(description = "联系手机", example = "13800138000")
    private String contactMobile;

    @Schema(description = "备注")
    private String remark;

}
