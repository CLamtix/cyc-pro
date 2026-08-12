package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端 - 房间上下架 Request VO
 */
@Schema(description = "管理端 - 房间上下架 Request VO")
@Data
public class MerchantRoomUpdateStatusReqVO {

    @Schema(description = "房间编号", example = "1")
    @NotNull(message = "房间编号不能为空")
    private Long id;

    @Schema(description = "目标状态 ON_SHELF/OFF_SHELF", example = "ON_SHELF")
    @NotBlank(message = "状态不能为空")
    @Size(max = 16)
    private String status;

}
