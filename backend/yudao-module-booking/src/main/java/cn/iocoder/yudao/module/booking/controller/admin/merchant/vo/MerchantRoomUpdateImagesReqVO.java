package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 管理端 - 更新房间图片 Request VO
 */
@Schema(description = "管理端 - 更新房间图片 Request VO")
@Data
public class MerchantRoomUpdateImagesReqVO {

    @Schema(description = "房间编号", example = "1")
    @NotNull(message = "房间编号不能为空")
    private Long id;

    @Schema(description = "相册 URL 列表（全量替换）")
    private List<String> imageUrls;

}
