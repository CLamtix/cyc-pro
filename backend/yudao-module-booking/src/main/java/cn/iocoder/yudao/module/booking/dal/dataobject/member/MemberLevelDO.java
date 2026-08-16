package cn.iocoder.yudao.module.booking.dal.dataobject.member;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 会员等级 DO
 */
@TableName("rb_member_level")
@KeySequence("rb_member_level_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberLevelDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 商户编号 */
    private Long merchantId;
    /** 等级编码 */
    private String levelCode;
    /** 等级名称 */
    private String levelName;
    /** 折扣基点，10000=100% */
    private Integer discountBp;
    /** 最低积分门槛 */
    private Integer minPoint;
    /** 权益 JSON */
    private String privilegesJson;

}
