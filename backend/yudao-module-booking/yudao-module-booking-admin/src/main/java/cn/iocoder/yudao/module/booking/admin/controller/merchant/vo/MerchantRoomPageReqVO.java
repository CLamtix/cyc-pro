package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端 - 房间分页 Request VO
 */
@Schema(description = "管理端 - 房间分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MerchantRoomPageReqVO extends PageParam {

    @Schema(description = "店铺编号（按店过滤；多店时建议必传）", example = "1")
    private Long shopId;

    @Schema(description = "商户编号（按商户过滤）", example = "1")
    private Long merchantId;

    @Schema(description = "房间名称", example = "阳光房")
    private String name;

    @Schema(description = "状态 DRAFT/ON_SHELF/OFF_SHELF", example = "ON_SHELF")
    private String status;

}
