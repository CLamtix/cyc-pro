package cn.iocoder.yudao.module.booking.controller.app.point.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * C 端 - 积分流水分页 Request VO
 */
@Schema(description = "C 端 - 积分流水分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AppPointLedgerPageReqVO extends PageParam {

    @Schema(description = "店铺入口码（优先）", example = "s1a2b3c4")
    private String shopCode;

    @Schema(description = "兼容旧企业码", example = "abc123")
    private String tenantCode;

}
