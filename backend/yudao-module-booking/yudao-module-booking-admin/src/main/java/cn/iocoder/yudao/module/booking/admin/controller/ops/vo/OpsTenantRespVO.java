package cn.iocoder.yudao.module.booking.admin.controller.ops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 运营端 - 租户 booking 巡检 Response VO
 */
@Schema(description = "运营端 - 租户 booking 巡检 Response VO")
@Data
public class OpsTenantRespVO {

    @Schema(description = "租户编号", example = "2")
    private Long id;

    @Schema(description = "企业名称")
    private String name;

    @Schema(description = "小程序入口 code")
    private String tenantCode;

    @Schema(description = "小程序主页路径", example = "pages/tenant/home?code=abc123")
    private String miniProgramPath;

    @Schema(description = "开业状态 DRAFT/OPEN/CLOSED")
    private String bookingStatus;

    @Schema(description = "开业时间")
    private LocalDateTime openedAt;

    @Schema(description = "业态")
    private String category;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系手机")
    private String contactMobile;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "系统租户状态：0 开启 1 停用")
    private Integer status;

}
