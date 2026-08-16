package cn.iocoder.yudao.module.booking.controller.admin.shop.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端 - 店铺开业 Response VO
 */
@Schema(description = "管理端 - 店铺开业 Response VO")
@Data
public class ShopOpenRespVO {

    @Schema(description = "店铺入口 code", example = "s1a2b3c4")
    private String shopCode;

    @Schema(description = "小程序路径", example = "pages/tenant/home?code=s1a2b3c4")
    private String miniProgramPath;

    @Schema(description = "开业时间")
    private LocalDateTime openedAt;

}
