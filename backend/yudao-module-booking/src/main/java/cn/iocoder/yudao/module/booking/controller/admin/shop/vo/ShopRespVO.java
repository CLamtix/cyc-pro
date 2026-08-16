package cn.iocoder.yudao.module.booking.controller.admin.shop.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 管理端 - 店铺 Response VO
 */
@Schema(description = "管理端 - 店铺 Response VO")
@Data
public class ShopRespVO {

    @Schema(description = "店铺编号", example = "1")
    private Long id;

    @Schema(description = "租户编号", example = "2")
    private Long tenantId;

    @Schema(description = "商户编号", example = "1")
    private Long merchantId;

    @Schema(description = "店铺入口 code", example = "s1a2b3c4")
    private String shopCode;

    @Schema(description = "小程序主页路径", example = "pages/tenant/home?code=s1a2b3c4")
    private String miniProgramPath;

    @Schema(description = "店铺名称")
    private String name;

    @Schema(description = "Logo")
    private String logoUrl;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "主页配置 JSON")
    private String configJson;

    @Schema(description = "开业状态 DRAFT/OPEN/CLOSED/CANCELLED", example = "DRAFT")
    private String bookingStatus;

    @Schema(description = "开业时间")
    private LocalDateTime openedAt;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
