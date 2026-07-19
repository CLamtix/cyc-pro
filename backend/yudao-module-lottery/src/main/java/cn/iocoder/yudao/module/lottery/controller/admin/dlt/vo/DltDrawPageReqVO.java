package cn.iocoder.yudao.module.lottery.controller.admin.dlt.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 大乐透开奖分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class DltDrawPageReqVO extends PageParam {

    @Schema(description = "期号，模糊匹配", example = "26076")
    private String lotteryDrawNum;

    @Schema(description = "开奖日期区间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate[] lotteryDrawTime;

}
