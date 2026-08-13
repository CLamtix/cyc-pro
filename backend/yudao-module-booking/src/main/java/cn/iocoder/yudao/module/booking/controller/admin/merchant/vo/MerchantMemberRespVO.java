package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端 - 企业会员 Response VO
 */
@Schema(description = "管理端 - 企业会员 Response VO")
@Data
public class MerchantMemberRespVO {

    @Schema(description = "会员编号")
    private Long id;
    @Schema(description = "C 端用户编号")
    private Long userId;
    @Schema(description = "微信昵称")
    private String nickname;
    @Schema(description = "脱敏手机")
    private String mobileMasked;
    @Schema(description = "等级编码")
    private String levelCode;
    @Schema(description = "等级名称")
    private String levelName;
    @Schema(description = "ENABLE/DISABLE")
    private String status;
    @Schema(description = "可用积分")
    private Integer pointBalance;
    @Schema(description = "冻结积分")
    private Integer pointFrozen;
    @Schema(description = "入会时间")
    private LocalDateTime joinedAt;
    @Schema(description = "到期时间")
    private LocalDateTime expireAt;

}
