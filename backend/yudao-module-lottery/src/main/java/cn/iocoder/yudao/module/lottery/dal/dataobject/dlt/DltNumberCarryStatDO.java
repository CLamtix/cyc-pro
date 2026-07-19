package cn.iocoder.yudao.module.lottery.dal.dataobject.dlt;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 * 大乐透号码带出统计 DO。
 * <p>
 * 统计规则：相邻两期之间，上一期每个号码与下一期同分区每个号码配对一次，累计带出次数。
 */
@TableName(value = "dlt_number_carry_stat", autoResultMap = true)
@KeySequence("dlt_number_carry_stat_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class DltNumberCarryStatDO extends TenantBaseDO {

    /**
     * 主键
     */
    private Long id;
    /**
     * 主号码（统计主体）
     */
    private Integer mainNumber;
    /**
     * 分区类型，见 {@link cn.iocoder.yudao.module.lottery.enums.dlt.DltNumberZoneEnum}
     */
    private String zoneType;
    /**
     * 带出号码次数，JSON 格式：{"6": 120, "7": 115}
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Integer> carryCountJson;
    /**
     * 按次数降序排列的带出号码，JSON 格式：[{"number": 6, "count": 120}]
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<CarryItem> carrySortedJson;

    @Data
    public static class CarryItem {

        private Integer number;
        private Integer count;

        public CarryItem() {
        }

        public CarryItem(Integer number, Integer count) {
            this.number = number;
            this.count = count;
        }

    }

}
