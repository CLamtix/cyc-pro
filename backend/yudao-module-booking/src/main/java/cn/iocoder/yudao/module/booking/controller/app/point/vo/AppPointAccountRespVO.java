package cn.iocoder.yudao.module.booking.controller.app.point.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * C 端 - 积分账户 Response VO
 */
@Schema(description = "C 端 - 积分账户 Response VO")
@Data
public class AppPointAccountRespVO {

    @Schema(description = "可用积分")
    private Integer balance;
    @Schema(description = "冻结积分")
    private Integer frozen;
    @Schema(description = "1 积分抵扣多少分")
    private Integer fenPerPoint;
    @Schema(description = "抵扣上限基点，10000=100%")
    private Integer maxDeductBp;

}
