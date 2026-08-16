package cn.iocoder.yudao.module.booking.controller.admin.ops.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 运营端 - 代维商家资料 Request VO
 */
@Schema(description = "运营端 - 代维商家资料 Request VO")
@Data
public class OpsMerchantUpdateProfileReqVO {

    @Schema(description = "租户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "租户编号不能为空")
    private Long tenantId;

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

    @Schema(description = "主页配置 JSON")
    private String configJson;

}
