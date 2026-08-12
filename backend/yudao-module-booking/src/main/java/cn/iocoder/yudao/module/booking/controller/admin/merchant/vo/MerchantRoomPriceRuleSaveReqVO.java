package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端 - 价格规则保存项
 */
@Schema(description = "管理端 - 价格规则保存项")
@Data
public class MerchantRoomPriceRuleSaveReqVO {

    @Schema(description = "规则类型 HOURLY/SLOT/PACKAGE", example = "HOURLY")
    @NotBlank(message = "规则类型不能为空")
    @Size(max = 16)
    private String ruleType;

    @Schema(description = "适用日 ALL/WEEKDAY/WEEKEND", example = "ALL")
    @Size(max = 16)
    private String dayType;

    @Schema(description = "规则开始时刻 HH:mm:ss", example = "09:00:00")
    private String startTime;

    @Schema(description = "规则结束时刻 HH:mm:ss", example = "22:00:00")
    private String endTime;

    @Schema(description = "时长（分钟）", example = "60")
    @Min(value = 1, message = "时长至少 1 分钟")
    private Integer durationMinutes;

    @Schema(description = "价格（分）", example = "3000")
    @NotNull(message = "价格不能为空")
    @Min(value = 0, message = "价格不能为负")
    private Integer priceFen;

    @Schema(description = "会员价（分）", example = "2700")
    @Min(value = 0, message = "会员价不能为负")
    private Integer memberPriceFen;

    @Schema(description = "押金（分）", example = "0")
    @Min(value = 0, message = "押金不能为负")
    private Integer depositFen;

    @Schema(description = "优先级，越大越优先", example = "0")
    private Integer priority;

    @Schema(description = "ENABLE/DISABLE", example = "ENABLE")
    @Size(max = 16)
    private String status;

}
