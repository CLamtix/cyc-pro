package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端 - 更新商户 Request VO（不含地址/config/booking_status）
 */
@Schema(description = "管理端 - 更新商户 Request VO")
@Data
public class MerchantUpdateReqVO {

    @Schema(description = "商户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商户编号不能为空")
    private Long id;

    @Schema(description = "展示简称", example = "星火")
    @Size(max = 32)
    private String shortName;

    @Schema(description = "Logo URL")
    @Size(max = 512)
    private String logoUrl;

    @Schema(description = "业态", example = "STUDY")
    @Size(max = 32)
    private String category;

    @Schema(description = "微信商户号")
    @Size(max = 32)
    private String wxMchId;

}
