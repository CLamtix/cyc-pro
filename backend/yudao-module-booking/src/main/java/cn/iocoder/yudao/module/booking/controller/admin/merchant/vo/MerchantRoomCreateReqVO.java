package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 管理端 - 创建房间 Request VO
 */
@Schema(description = "管理端 - 创建房间 Request VO")
@Data
public class MerchantRoomCreateReqVO {

    @Schema(description = "店铺编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "店铺编号不能为空")
    private Long shopId;

    @Schema(description = "房间名称", example = "阳光房 A")
    @NotBlank(message = "房间名称不能为空")
    @Size(max = 64)
    private String name;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "封面图")
    @Size(max = 512)
    private String coverUrl;

    @Schema(description = "相册 URL 列表")
    private List<String> imageUrls;

    @Schema(description = "容纳人数", example = "4")
    private Integer capacity;

    @Schema(description = "标签")
    private List<String> tags;

    @Schema(description = "面积（平方米）")
    private BigDecimal areaSqm;

    @Schema(description = "排序", example = "0")
    private Integer sortNo;

    @Schema(description = "价格规则")
    @Valid
    private List<MerchantRoomPriceRuleSaveReqVO> priceRules;

}
