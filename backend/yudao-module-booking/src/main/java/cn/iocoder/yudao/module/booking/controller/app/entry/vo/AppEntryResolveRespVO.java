package cn.iocoder.yudao.module.booking.controller.app.entry.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * C 端 - 入口码解析（shop / merchant）
 */
@Schema(description = "C 端 - 入口码解析 Response VO")
@Data
public class AppEntryResolveRespVO {

    public static final String TYPE_SHOP = "SHOP";
    public static final String TYPE_MERCHANT = "MERCHANT";

    @Schema(description = "入口类型：SHOP / MERCHANT", example = "SHOP")
    private String type;

    @Schema(description = "店铺 code（type=SHOP 时）")
    private String shopCode;

    @Schema(description = "商户 code（type=MERCHANT 时）")
    private String merchantCode;

    @Schema(description = "展示名称")
    private String name;

}
