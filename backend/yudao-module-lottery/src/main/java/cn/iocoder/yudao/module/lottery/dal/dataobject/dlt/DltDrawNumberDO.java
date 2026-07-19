package cn.iocoder.yudao.module.lottery.dal.dataobject.dlt;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 大乐透开奖号码 DO。
 * <p>
 * 每期开奖在表中存两条记录，以 {@link #sortType} 区分；号码格式为前 5 个红球 + 后 2 个蓝球。
 */
@TableName("dlt_draw_number")
@KeySequence("dlt_draw_number_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class DltDrawNumberDO extends TenantBaseDO {

    /**
     * 主键
     */
    private Long id;
    /**
     * 开奖主表 ID
     */
    private Long drawId;
    /**
     * 排序类型，见 {@link cn.iocoder.yudao.module.lottery.enums.dlt.DltNumberSortTypeEnum}
     */
    private String sortType;
    private Integer red1;
    private Integer red2;
    private Integer red3;
    private Integer red4;
    private Integer red5;
    private Integer blue1;
    private Integer blue2;

}
