package cn.iocoder.yudao.module.booking.dal.dataobject.iot;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 房间设备绑定 DO
 */
@TableName("rb_room_device")
@KeySequence("rb_room_device_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomDeviceDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 房间编号 */
    private Long roomId;
    /** 设备编号 */
    private Long deviceId;
    /** POWER */
    private String bindType;

}
