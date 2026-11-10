package cn.iocoder.yudao.module.booking.app.controller.point.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * C 端 - 积分流水 Response VO
 */
@Schema(description = "C 端 - 积分流水 Response VO")
@Data
public class AppPointLedgerRespVO {

    @Schema(description = "流水编号")
    private Long id;
    @Schema(description = "变动积分（+/-）")
    private Integer changeAmount;
    @Schema(description = "变动后余额")
    private Integer balanceAfter;
    @Schema(description = "业务类型")
    private String bizType;
    @Schema(description = "业务单号")
    private String bizId;
    @Schema(description = "备注")
    private String remark;
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
