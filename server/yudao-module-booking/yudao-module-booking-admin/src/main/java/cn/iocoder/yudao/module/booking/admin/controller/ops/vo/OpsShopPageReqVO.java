package cn.iocoder.yudao.module.booking.admin.controller.ops.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 运营端 - 店铺巡检分页 Request VO
 */
@Schema(description = "运营端 - 店铺巡检分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OpsShopPageReqVO extends PageParam {

    @Schema(description = "租户编号", example = "2")
    private Long tenantId;

    @Schema(description = "商户编号", example = "1")
    private Long merchantId;

    @Schema(description = "店铺 code", example = "s1a2b3c4")
    private String shopCode;

    @Schema(description = "店铺名称", example = "静安")
    private String name;

    @Schema(description = "开业状态 DRAFT/OPEN/CLOSED/CANCELLED", example = "OPEN")
    private String bookingStatus;

}
