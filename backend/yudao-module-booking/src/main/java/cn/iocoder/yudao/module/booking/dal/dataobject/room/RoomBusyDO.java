package cn.iocoder.yudao.module.booking.dal.dataobject.room;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 房间占用区间 DO（连续时长模式）
 */
@TableName("rb_room_busy")
@KeySequence("rb_room_busy_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomBusyDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 房间编号 */
    private Long roomId;
    /** 占用开始时间 */
    private LocalDateTime startAt;
    /** 占用结束时间 */
    private LocalDateTime endAt;
    /** 关联订单编号 */
    private Long orderId;
    /** HOLD/CONFIRMED/RELEASED */
    private String status;

}
