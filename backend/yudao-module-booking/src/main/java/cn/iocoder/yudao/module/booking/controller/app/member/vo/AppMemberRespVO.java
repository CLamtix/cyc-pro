package cn.iocoder.yudao.module.booking.controller.app.member.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * C 端 - 当前企业会员 Response VO
 */
@Schema(description = "C 端 - 当前企业会员 Response VO")
@Data
public class AppMemberRespVO {

    @Schema(description = "会员编号")
    private Long id;
    @Schema(description = "C 端用户编号")
    private Long userId;
    @Schema(description = "等级编码")
    private String levelCode;
    @Schema(description = "等级名称")
    private String levelName;
    @Schema(description = "折扣基点，10000=100%")
    private Integer discountBp;
    @Schema(description = "ENABLE/DISABLE")
    private String status;
    @Schema(description = "入会时间")
    private LocalDateTime joinedAt;
    @Schema(description = "到期时间")
    private LocalDateTime expireAt;

}
