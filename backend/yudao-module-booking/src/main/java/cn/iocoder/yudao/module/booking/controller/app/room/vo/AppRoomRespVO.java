package cn.iocoder.yudao.module.booking.controller.app.room.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * C 端 - 房间详情 / 列表项 Response VO
 */
@Schema(description = "C 端 - 房间 Response VO")
@Data
public class AppRoomRespVO {

    @Schema(description = "房间编号")
    private Long id;
    @Schema(description = "名称")
    private String name;
    @Schema(description = "描述")
    private String description;
    @Schema(description = "封面图")
    private String coverUrl;
    @Schema(description = "容纳人数")
    private Integer capacity;
    @Schema(description = "标签")
    private List<String> tags;
    @Schema(description = "面积")
    private BigDecimal areaSqm;
    @Schema(description = "起价（分）")
    private Integer startingPriceFen;
    @Schema(description = "相册")
    private List<String> imageUrls;
    @Schema(description = "启用中的价格规则")
    private List<PriceRule> priceRules;

    /**
     * 价格规则（C 端只读）
     */
    @Schema(description = "价格规则")
    @Data
    public static class PriceRule {
        @Schema(description = "规则类型")
        private String ruleType;
        @Schema(description = "适用日")
        private String dayType;
        @Schema(description = "时长（分钟）")
        private Integer durationMinutes;
        @Schema(description = "价格（分）")
        private Integer priceFen;
        @Schema(description = "会员价（分）")
        private Integer memberPriceFen;
        @Schema(description = "押金（分）")
        private Integer depositFen;
    }

}
