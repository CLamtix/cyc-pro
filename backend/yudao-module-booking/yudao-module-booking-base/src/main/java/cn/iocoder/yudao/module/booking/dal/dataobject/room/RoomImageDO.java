package cn.iocoder.yudao.module.booking.dal.dataobject.room;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 房间图片 DO
 */
@TableName("rb_room_image")
@KeySequence("rb_room_image_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomImageDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 房间编号 */
    private Long roomId;
    /** 图片地址 */
    private String url;
    /** 排序 */
    private Integer sortNo;

}
