package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理端 - 更新企业资料 Request VO
 */
@Schema(description = "管理端 - 更新企业资料 Request VO")
@Data
public class MerchantTenantUpdateProfileReqVO {

    @Schema(description = "企业名称", example = "星火自习室")
    @Size(max = 30)
    private String name;

    @Schema(description = "展示简称", example = "星火")
    @Size(max = 32)
    private String shortName;

    @Schema(description = "Logo URL")
    @Size(max = 512)
    private String logoUrl;

    @Schema(description = "业态", example = "STUDY")
    @Size(max = 32)
    private String category;

    @Schema(description = "地址")
    @Size(max = 256)
    private String address;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "微信商户号")
    @Size(max = 32)
    private String wxMchId;

    @Schema(description = "主页配置 JSON（banners/notice/themeColor/businessHours/csEnabled）")
    private String configJson;

    @Schema(description = "联系人")
    @Size(max = 30)
    private String contactName;

    @Schema(description = "联系手机")
    @Size(max = 20)
    private String contactMobile;

}
