package cn.iocoder.yudao.module.booking.controller.admin.merchant.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端 - 客服会话分页 Request VO
 */
@Schema(description = "管理端 - 客服会话分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MerchantCsSessionPageReqVO extends PageParam {

    @Schema(description = "OPEN/CLOSED")
    private String status;

    @Schema(description = "商户编号")
    private Long merchantId;

    @Schema(description = "店铺编号")
    private Long shopId;

    @Schema(description = "C 端用户编号")
    private Long userId;

}
