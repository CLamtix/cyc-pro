package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端 - 商户 Response VO
 */
@Schema(description = "管理端 - 商户 Response VO")
@Data
public class MerchantRespVO {

    @Schema(description = "商户编号", example = "1")
    private Long id;

    @Schema(description = "租户编号", example = "2")
    private Long tenantId;

    @Schema(description = "商户入口 code", example = "m1a2b3c4")
    private String merchantCode;

    @Schema(description = "展示简称", example = "星火")
    private String shortName;

    @Schema(description = "Logo")
    private String logoUrl;

    @Schema(description = "业态", example = "STUDY")
    private String category;

    @Schema(description = "状态 DRAFT/OPEN/CLOSED/CANCELLED", example = "DRAFT")
    private String status;

    @Schema(description = "微信商户号")
    private String wxMchId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
