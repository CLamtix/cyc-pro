package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端 - 房间 Response VO
 */
@Schema(description = "管理端 - 房间 Response VO")
@Data
public class MerchantRoomRespVO {

    @Schema(description = "房间编号")
    private Long id;
    @Schema(description = "商户编号")
    private Long merchantId;
    @Schema(description = "店铺编号")
    private Long shopId;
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
    @Schema(description = "DRAFT/ON_SHELF/OFF_SHELF")
    private String status;
    @Schema(description = "排序")
    private Integer sortNo;
    @Schema(description = "起价（分）")
    private Integer startingPriceFen;
    @Schema(description = "相册")
    private List<String> imageUrls;
    @Schema(description = "价格规则")
    private List<PriceRule> priceRules;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 价格规则项
     */
    @Schema(description = "价格规则项")
    @Data
    public static class PriceRule {
        @Schema(description = "规则编号")
        private Long id;
        @Schema(description = "规则类型")
        private String ruleType;
        @Schema(description = "适用日")
        private String dayType;
        @Schema(description = "开始时刻")
        private String startTime;
        @Schema(description = "结束时刻")
        private String endTime;
        @Schema(description = "时长（分钟）")
        private Integer durationMinutes;
        @Schema(description = "价格（分）")
        private Integer priceFen;
        @Schema(description = "会员价（分）")
        private Integer memberPriceFen;
        @Schema(description = "押金（分）")
        private Integer depositFen;
        @Schema(description = "优先级")
        private Integer priority;
        @Schema(description = "ENABLE/DISABLE")
        private String status;
    }

}
