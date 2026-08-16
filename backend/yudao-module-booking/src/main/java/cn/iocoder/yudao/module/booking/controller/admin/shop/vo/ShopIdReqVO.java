package cn.iocoder.yudao.module.booking.controller.admin.shop.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端 / 运营端 - 店铺编号 Request VO
 */
@Schema(description = "店铺编号 Request VO")
@Data
public class ShopIdReqVO {

    @Schema(description = "店铺编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "店铺编号不能为空")
    private Long id;

}
