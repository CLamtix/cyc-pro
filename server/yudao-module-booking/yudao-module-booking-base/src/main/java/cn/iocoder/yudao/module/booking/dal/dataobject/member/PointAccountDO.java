package cn.iocoder.yudao.module.booking.dal.dataobject.member;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 积分账户 DO（按租户 + C 端用户）
 */
@TableName("rb_point_account")
@KeySequence("rb_point_account_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointAccountDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 商户编号 */
    private Long merchantId;
    /** C 端用户编号 */
    private Long userId;
    /** 可用积分 */
    private Integer balance;
    /** 冻结积分（下单预扣未确认） */
    private Integer frozen;
    /** 余额更新时间 */
    private LocalDateTime updatedAt;

}
