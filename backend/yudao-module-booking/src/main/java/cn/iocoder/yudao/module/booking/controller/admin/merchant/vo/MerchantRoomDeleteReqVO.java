package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端 - 删除房间 Request VO
 */
@Schema(description = "管理端 - 删除房间 Request VO")
@Data
public class MerchantRoomDeleteReqVO {

    @Schema(description = "房间编号", example = "1")
    @NotNull(message = "房间编号不能为空")
    private Long id;

}
