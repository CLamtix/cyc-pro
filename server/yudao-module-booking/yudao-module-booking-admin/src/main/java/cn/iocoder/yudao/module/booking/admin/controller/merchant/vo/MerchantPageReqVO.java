package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端 - 商户分页 Request VO
 */
@Schema(description = "管理端 - 商户分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MerchantPageReqVO extends PageParam {

    @Schema(description = "展示简称", example = "星火")
    private String shortName;

    @Schema(description = "状态 DRAFT/OPEN/CLOSED/CANCELLED", example = "DRAFT")
    private String status;

}
