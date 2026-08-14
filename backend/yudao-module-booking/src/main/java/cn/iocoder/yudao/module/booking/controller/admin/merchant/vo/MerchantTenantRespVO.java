package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端 - 本企业资料 Response VO
 */
@Schema(description = "管理端 - 本企业资料 Response VO")
@Data
public class MerchantTenantRespVO {

    @Schema(description = "租户编号", example = "1")
    private Long id;

    @Schema(description = "企业名称", example = "星火自习室")
    private String name;

    @Schema(description = "小程序入口 code", example = "abc123")
    private String tenantCode;

    @Schema(description = "小程序主页路径", example = "pages/tenant/home?code=abc123")
    private String miniProgramPath;

    @Schema(description = "展示简称", example = "星火")
    private String shortName;

    @Schema(description = "Logo")
    private String logoUrl;

    @Schema(description = "业态", example = "STUDY")
    private String category;

    @Schema(description = "开业状态 DRAFT/OPEN/CLOSED", example = "DRAFT")
    private String bookingStatus;

    @Schema(description = "开业时间")
    private LocalDateTime openedAt;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "微信商户号")
    private String wxMchId;

    @Schema(description = "主页配置 JSON")
    private String configJson;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "联系手机")
    private String contactMobile;

}
