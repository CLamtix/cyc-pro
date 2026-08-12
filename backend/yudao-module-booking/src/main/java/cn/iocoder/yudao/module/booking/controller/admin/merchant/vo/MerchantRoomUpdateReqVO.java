package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 管理端 - 更新房间 Request VO
 */
@Schema(description = "管理端 - 更新房间 Request VO")
@Data
public class MerchantRoomUpdateReqVO {

    @Schema(description = "房间编号", example = "1")
    @NotNull(message = "房间编号不能为空")
    private Long id;

    @Schema(description = "房间名称", example = "阳光房 A")
    @NotBlank(message = "房间名称不能为空")
    @Size(max = 64)
    private String name;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "封面图")
    @Size(max = 512)
    private String coverUrl;

    @Schema(description = "容纳人数", example = "4")
    private Integer capacity;

    @Schema(description = "标签")
    private List<String> tags;

    @Schema(description = "面积（平方米）")
    private BigDecimal areaSqm;

    @Schema(description = "排序", example = "0")
    private Integer sortNo;

}
