package cn.iocoder.yudao.module.booking.controller.admin.ops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 运营端 - 店铺巡检 Response VO
 */
@Schema(description = "运营端 - 店铺巡检 Response VO")
@Data
public class OpsShopRespVO {

    @Schema(description = "店铺编号", example = "1")
    private Long id;

    @Schema(description = "租户编号", example = "2")
    private Long tenantId;

    @Schema(description = "商户编号", example = "1")
    private Long merchantId;

    @Schema(description = "店铺入口 code")
    private String shopCode;

    @Schema(description = "小程序主页路径")
    private String miniProgramPath;

    @Schema(description = "店铺名称")
    private String name;

    @Schema(description = "开业状态 DRAFT/OPEN/CLOSED/CANCELLED")
    private String bookingStatus;

    @Schema(description = "开业时间")
    private LocalDateTime openedAt;

    @Schema(description = "商户 code")
    private String merchantCode;

    @Schema(description = "商户简称")
    private String merchantShortName;

    @Schema(description = "微信商户号")
    private String wxMchId;

}
