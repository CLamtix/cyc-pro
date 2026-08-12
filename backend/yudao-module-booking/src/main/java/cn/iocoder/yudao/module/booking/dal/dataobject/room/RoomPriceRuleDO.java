package cn.iocoder.yudao.module.booking.dal.dataobject.room;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalTime;

/**
 * 房间价格规则 DO
 */
@TableName("rb_room_price_rule")
@KeySequence("rb_room_price_rule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomPriceRuleDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 房间编号 */
    private Long roomId;
    /** 规则类型 */
    private String ruleType;
    /** 适用日类型 */
    private String dayType;
    /** 规则开始时刻 */
    private LocalTime startTime;
    /** 规则结束时刻 */
    private LocalTime endTime;
    /** 时长（分钟） */
    private Integer durationMinutes;
    /** 价格（分） */
    private Integer priceFen;
    /** 会员价（分） */
    private Integer memberPriceFen;
    /** 押金（分） */
    private Integer depositFen;
    /** 优先级 */
    private Integer priority;
    /** ENABLE/DISABLE */
    private String status;

}
