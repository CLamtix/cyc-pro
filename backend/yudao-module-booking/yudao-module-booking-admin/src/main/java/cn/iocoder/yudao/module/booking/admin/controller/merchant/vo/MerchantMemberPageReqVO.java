package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端 - 企业会员分页 Request VO
 */
@Schema(description = "管理端 - 企业会员分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MerchantMemberPageReqVO extends PageParam {

    @Schema(description = "商户编号（多商户时建议传）")
    private Long merchantId;

    @Schema(description = "C 端用户编号")
    private Long userId;

    @Schema(description = "联系手机（按订单脱敏前号码模糊）")
    private String mobile;

    @Schema(description = "ENABLE/DISABLE")
    private String status;

    @Schema(description = "等级编码")
    private String levelCode;

}
