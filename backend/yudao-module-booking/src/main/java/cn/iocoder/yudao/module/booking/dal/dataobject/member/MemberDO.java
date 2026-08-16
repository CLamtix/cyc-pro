package cn.iocoder.yudao.module.booking.dal.dataobject.member;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 企业会员档案 DO：微信登录静默开会员
 */
@TableName("rb_member")
@KeySequence("rb_member_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 商户编号 */
    private Long merchantId;
    /** C 端用户编号（MEMBER 类型） */
    private Long userId;
    /** 会员等级编码 */
    private String levelCode;
    /** ENABLE/DISABLE */
    private String status;
    /** 入会时间 */
    private LocalDateTime joinedAt;
    /** 会员到期时间 */
    private LocalDateTime expireAt;

}
