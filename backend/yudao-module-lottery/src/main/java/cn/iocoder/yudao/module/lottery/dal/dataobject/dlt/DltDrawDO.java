package cn.iocoder.yudao.module.lottery.dal.dataobject.dlt;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 大乐透开奖主表 DO，字段命名与体彩开奖 JSON 保持一致（camelCase）。
 * <p>
 * 号码、奖级等一对多数据拆至 {@link DltDrawNumberDO}、{@link DltPrizeLevelDO}。
 */
@TableName("dlt_draw")
@KeySequence("dlt_draw_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class DltDrawDO extends TenantBaseDO {

    /**
     * 主键
     */
    private Long id;
    /**
     * 期号
     */
    private String lotteryDrawNum;
    /**
     * 开奖日期
     */
    private LocalDate lotteryDrawTime;
    /**
     * 开奖状态
     */
    private Integer lotteryDrawStatus;
    /**
     * 游戏名称
     */
    private String lotteryGameName;
    /**
     * 游戏编号
     */
    private String lotteryGameNum;
    /**
     * 销售总额
     */
    private BigDecimal totalSaleAmount;
    /**
     * 开奖前奖池
     */
    private BigDecimal poolBalance;
    /**
     * 开奖后奖池，对应 JSON {@code poolBalanceAfterdraw}（源字段拼写保留）
     */
    private BigDecimal poolBalanceAfterdraw;
    /**
     * 开奖 PDF 链接
     */
    private String drawPdfUrl;

}
