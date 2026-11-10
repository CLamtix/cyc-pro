package cn.iocoder.yudao.module.booking.admin.controller.ops.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 运营端 - 跨租户订单巡检分页 Request VO
 */
@Schema(description = "运营端 - 跨租户订单巡检分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OpsOrderPageReqVO extends PageParam {

    @Schema(description = "租户编号")
    private Long tenantId;

    @Schema(description = "订单状态", example = "PAID")
    private String status;

    @Schema(description = "业务单号")
    private String orderNo;

}
