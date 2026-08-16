package cn.iocoder.yudao.module.booking.dal.dataobject.member;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 积分流水 DO。余额只经本表记账变更；(biz_type, biz_id) 幂等
 */
@TableName("rb_point_ledger")
@KeySequence("rb_point_ledger_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointLedgerDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 商户编号 */
    private Long merchantId;
    /** C 端用户编号 */
    private Long userId;
    /** 积分账户编号 */
    private Long accountId;
    /** 变动积分（+/-） */
    private Integer changeAmount;
    /** 变动后可用余额 */
    private Integer balanceAfter;
    /** ORDER_REWARD/DEDUCT/DEDUCT_ROLLBACK/ADJUST/EXCHANGE */
    private String bizType;
    /** 业务单号 */
    private String bizId;
    /** 备注 */
    private String remark;

}
