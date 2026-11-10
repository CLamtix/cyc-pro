package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端 - 下发指令 Response VO
 */
@Schema(description = "管理端 - 下发指令 Response VO")
@Data
public class MerchantDeviceCommandRespVO {

    @Schema(description = "请求唯一标识")
    private String requestId;
    @Schema(description = "指令状态")
    private String status;

}
