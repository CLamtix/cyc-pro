package cn.iocoder.yudao.module.booking.admin.controller.merchant.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端 - 本企业短信记录分页 Request VO
 */
@Schema(description = "管理端 - 本企业短信记录分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MerchantSmsLogPageReqVO extends PageParam {

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "模板编码")
    private String templateCode;

    @Schema(description = "发送状态：0 初始化 / 10 成功 / 20 失败")
    private Integer sendStatus;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
