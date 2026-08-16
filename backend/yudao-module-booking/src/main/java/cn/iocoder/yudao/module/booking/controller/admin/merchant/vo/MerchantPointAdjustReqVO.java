package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端 - 积分人工调账 Request VO
 */
@Schema(description = "管理端 - 积分人工调账 Request VO")
@Data
public class MerchantPointAdjustReqVO {

    @Schema(description = "商户编号（多商户时建议传；不传则取租户下首家商户）")
    private Long merchantId;

    @Schema(description = "C 端用户编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "用户编号不能为空")
    private Long userId;

    @Schema(description = "变动积分（正加负减，不能为 0）", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @NotNull(message = "调账数量不能为空")
    private Integer changeAmount;

    @Schema(description = "备注")
    @Size(max = 256)
    private String remark;

}
