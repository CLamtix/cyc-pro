package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端 - 商户编号 Request VO
 */
@Schema(description = "管理端 - 商户编号 Request VO")
@Data
public class MerchantIdReqVO {

    @Schema(description = "商户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商户编号不能为空")
    private Long id;

}
