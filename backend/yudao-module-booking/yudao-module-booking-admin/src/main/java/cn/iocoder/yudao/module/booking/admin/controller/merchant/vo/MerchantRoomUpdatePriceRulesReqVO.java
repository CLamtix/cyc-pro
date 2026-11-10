package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 管理端 - 更新价格规则 Request VO
 */
@Schema(description = "管理端 - 更新价格规则 Request VO")
@Data
public class MerchantRoomUpdatePriceRulesReqVO {

    @Schema(description = "房间编号", example = "1")
    @NotNull(message = "房间编号不能为空")
    private Long id;

    @Schema(description = "价格规则（全量替换）")
    @NotEmpty(message = "价格规则不能为空")
    @Valid
    private List<MerchantRoomPriceRuleSaveReqVO> priceRules;

}
