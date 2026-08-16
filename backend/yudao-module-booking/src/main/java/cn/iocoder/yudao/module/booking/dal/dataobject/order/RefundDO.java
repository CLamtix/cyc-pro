package cn.iocoder.yudao.module.booking.dal.dataobject.order;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 退款单 DO
 */
@TableName("rb_refund")
@KeySequence("rb_refund_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 商户编号 */
    private Long merchantId;
    /** 店铺编号 */
    private Long shopId;
    /** 订单编号 */
    private Long orderId;
    /** 支付单编号 */
    private Long paymentId;
    /** 退款单号 */
    private String refundNo;
    /** 退款金额（分） */
    private Integer amountFen;
    /** 原因 */
    private String reason;
    /** INIT/SUCCESS/FAIL */
    private String status;
    /** 微信退款单号 */
    private String wxRefundId;
    /** 回调原文 */
    private String notifyRaw;

}
