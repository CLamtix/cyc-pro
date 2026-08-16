package cn.iocoder.yudao.module.booking.controller.admin.shop.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理端 - 创建店铺 Request VO
 */
@Schema(description = "管理端 - 创建店铺 Request VO")
@Data
public class ShopCreateReqVO {

    @Schema(description = "商户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商户编号不能为空")
    private Long merchantId;

    @Schema(description = "店铺名称", example = "星火·静安店")
    @Size(max = 64)
    private String name;

    @Schema(description = "Logo URL")
    @Size(max = 512)
    private String logoUrl;

    @Schema(description = "地址")
    @Size(max = 256)
    private String address;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "主页配置 JSON")
    private String configJson;

}
