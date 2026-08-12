package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端 - 设备 Response VO
 */
@Schema(description = "管理端 - 设备 Response VO")
@Data
public class MerchantDeviceRespVO {

    @Schema(description = "设备编号")
    private Long id;
    @Schema(description = "设备序列号")
    private String deviceSn;
    @Schema(description = "设备名称")
    private String deviceName;
    @Schema(description = "网关类型")
    private String gatewayType;
    @Schema(description = "在线状态")
    private String onlineStatus;
    @Schema(description = "最后心跳")
    private String lastHeartbeatAt;
    @Schema(description = "启用状态")
    private String status;
    @Schema(description = "绑定房间编号")
    private Long roomId;
    @Schema(description = "创建时间")
    private String createTime;

}
