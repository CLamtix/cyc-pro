package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端 - 指令记录分页 Request VO
 */
@Schema(description = "管理端 - 指令记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MerchantIotCommandPageReqVO extends PageParam {

    @Schema(description = "设备编号")
    private Long deviceId;

    @Schema(description = "订单编号")
    private Long orderId;

    @Schema(description = "指令类型")
    private String command;

    @Schema(description = "状态")
    private String status;

}
