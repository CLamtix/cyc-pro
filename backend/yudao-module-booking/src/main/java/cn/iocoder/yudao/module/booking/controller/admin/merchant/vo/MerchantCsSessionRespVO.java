package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端 - 客服会话 Response VO
 */
@Schema(description = "管理端 - 客服会话 Response VO")
@Data
public class MerchantCsSessionRespVO {

    @Schema(description = "会话编号")
    private Long id;

    @Schema(description = "用户编号")
    private Long userId;

    @Schema(description = "接待员工编号")
    private Long staffId;

    @Schema(description = "OPEN/CLOSED")
    private String status;

    @Schema(description = "最后消息时间")
    private LocalDateTime lastMsgAt;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
