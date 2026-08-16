package cn.iocoder.yudao.module.booking.controller.app.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * C 端 - 商户下店铺列表（merchant_code 选店）
 */
@Schema(description = "C 端 - 商户店铺列表 Response VO")
@Data
public class AppMerchantShopsRespVO {

    @Schema(description = "商户 code", example = "m1a2b3c4")
    private String merchantCode;

    @Schema(description = "商户名称")
    private String name;

    @Schema(description = "Logo")
    private String logoUrl;

    @Schema(description = "店铺列表")
    private List<ShopItem> shops;

    @Schema(description = "店铺项")
    @Data
    public static class ShopItem {
        @Schema(description = "店铺 code")
        private String shopCode;
        @Schema(description = "店铺名称")
        private String name;
        @Schema(description = "Logo")
        private String logoUrl;
        @Schema(description = "地址")
        private String address;
        @Schema(description = "开业状态", example = "OPEN")
        private String status;
        @Schema(description = "营业时间")
        private String businessHours;
    }

}
