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

    @Schema(description = "店铺入口码（优先）", example = "s1a2b3c4")
    private String shopCode;

    @Schema(description = "兼容旧企业码；不传则查全部", example = "abc123")
    private String tenantCode;

    @Schema(description = "订单状态", example = "CREATED")
    private String status;

}
