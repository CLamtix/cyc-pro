package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端 - 设备分页 Request VO
 */
@Schema(description = "管理端 - 设备分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MerchantDevicePageReqVO extends PageParam {

    @Schema(description = "设备序列号")
    private String deviceSn;

    @Schema(description = "设备名称")
    private String deviceName;

    @Schema(description = "在线状态 ONLINE/OFFLINE")
    private String onlineStatus;

    @Schema(description = "启用状态 ENABLE/DISABLE")
    private String status;

}
