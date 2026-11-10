package cn.iocoder.yudao.module.booking.dal.dataobject.order;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 支付单 DO
 */
@TableName("rb_payment")
@KeySequence("rb_payment_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 商户编号 */
    private Long merchantId;
    /** 店铺编号 */
    private Long shopId;
    /** 订单编号 */
    private Long orderId;
    /** 业务单号 */
    private String orderNo;
    /** 支付单号 */
    private String payNo;
    /** 渠道 WECHAT */
    private String channel;
    /** 渠道交易号 */
    private String transactionId;
    /** 金额（分） */
    private Integer amountFen;
    /** INIT/SUCCESS/FAIL/CLOSED */
    private String status;
    /** 预支付标识 */
    private String prepayId;
    /** 回调原文 */
    private String notifyRaw;
    /** 支付成功时间 */
    private LocalDateTime paidAt;

}
