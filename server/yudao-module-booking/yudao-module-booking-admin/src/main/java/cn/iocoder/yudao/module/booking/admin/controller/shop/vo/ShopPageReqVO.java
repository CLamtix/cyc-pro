package cn.iocoder.yudao.module.booking.admin.controller.shop.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端 - 店铺分页 Request VO
 */
@Schema(description = "管理端 - 店铺分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ShopPageReqVO extends PageParam {

    @Schema(description = "商户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "商户编号不能为空")
    private Long merchantId;

    @Schema(description = "店铺名称", example = "静安")
    private String name;

    @Schema(description = "开业状态 DRAFT/OPEN/CLOSED/CANCELLED", example = "DRAFT")
    private String bookingStatus;

}
