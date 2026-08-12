package cn.iocoder.yudao.module.booking.controller.app.order.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * C 端 - 我的订单分页 Request VO
 */
@Schema(description = "C 端 - 我的订单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AppOrderPageReqVO extends PageParam {

    @Schema(description = "企业 code，不传则查全部", example = "abc123")
    private String tenantCode;

    @Schema(description = "订单状态", example = "CREATED")
    private String status;

}
