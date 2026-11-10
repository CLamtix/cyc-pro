package cn.iocoder.yudao.module.booking.dal.dataobject.room;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 房间 DO
 */
@TableName("rb_room")
@KeySequence("rb_room_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 商户编号 */
    private Long merchantId;
    /** 店铺编号 */
    private Long shopId;
    /** 房间名称 */
    private String name;
    /** 描述 */
    private String description;
    /** 封面图 */
    private String coverUrl;
    /** 容纳人数 */
    private Integer capacity;
    /** 标签（逗号分隔或 JSON） */
    private String tags;
    /** 面积 */
    private BigDecimal areaSqm;
    /** DRAFT/ON_SHELF/OFF_SHELF */
    private String status;
    /** 排序 */
    private Integer sortNo;

}
