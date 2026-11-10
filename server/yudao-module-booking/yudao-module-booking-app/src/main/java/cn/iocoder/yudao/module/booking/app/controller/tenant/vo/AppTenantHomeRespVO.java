package cn.iocoder.yudao.module.booking.app.controller.tenant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * C 端 - 企业主页聚合 Response VO
 */
@Schema(description = "C 端 - 企业主页聚合 Response VO")
@Data
public class AppTenantHomeRespVO {

    @Schema(description = "企业信息")
    private TenantInfo tenant;

    @Schema(description = "主页配置")
    private HomeConfig home;

    @Schema(description = "房间摘要列表")
    private List<RoomSummary> rooms;

    @Schema(description = "企业信息")
    @Data
    public static class TenantInfo {
        @Schema(description = "企业 code", example = "abc123")
        private String code;
        @Schema(description = "企业名称")
        private String name;
        @Schema(description = "Logo")
        private String logoUrl;
        @Schema(description = "开业状态", example = "OPEN")
        private String status;
        @Schema(description = "地址")
        private String address;
        @Schema(description = "纬度")
        private BigDecimal latitude;
        @Schema(description = "经度")
        private BigDecimal longitude;
        @Schema(description = "联系电话")
        private String contactMobile;
    }

    @Schema(description = "主页配置")
    @Data
    public static class HomeConfig {
        @Schema(description = "Banner 图")
        private List<String> banners;
        @Schema(description = "公告")
        private String notice;
        @Schema(description = "主题色")
        private String themeColor;
        @Schema(description = "营业时间")
        private String businessHours;
        @Schema(description = "是否开启客服")
        private Boolean csEnabled;
    }

    @Schema(description = "房间摘要")
    @Data
    public static class RoomSummary {
        @Schema(description = "房间编号")
        private Long id;
        @Schema(description = "名称")
        private String name;
        @Schema(description = "封面")
        private String coverUrl;
        @Schema(description = "容纳人数")
        private Integer capacity;
        @Schema(description = "起价（分）")
        private Integer startingPriceFen;
        @Schema(description = "标签")
        private List<String> tags;
    }

}
