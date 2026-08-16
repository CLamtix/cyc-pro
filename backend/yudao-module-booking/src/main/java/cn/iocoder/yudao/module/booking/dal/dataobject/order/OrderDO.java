package cn.iocoder.yudao.module.booking.dal.dataobject.order;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 预约订单 DO
 */
@TableName("rb_order")
@KeySequence("rb_order_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDO extends TenantBaseDO {

    @TableId
    private Long id;
    /** 业务单号 */
    private String orderNo;
    /** 商户编号 */
    private Long merchantId;
    /** 店铺编号 */
    private Long shopId;
    /** C 端用户编号 */
    private Long userId;
    /** 房间编号 */
    private Long roomId;
    /** 预约开始 */
    private LocalDateTime startAt;
    /** 预约结束 */
    private LocalDateTime endAt;
    /** 应付（分） */
    private Integer amountFen;
    /** 优惠（分） */
    private Integer discountFen;
    /** 积分抵扣金额（分） */
    private Integer pointDeductFen;
    /** 实付（分） */
    private Integer payAmountFen;
    /** 押金（分） */
    private Integer depositFen;
    /** CREATED/PAID/IN_USE/COMPLETED/CANCELLED/CLOSED */
    private String status;
    /** UNPAID/PAID/REFUNDING/REFUNDED */
    private String payStatus;
    /** UNKNOWN/ON/OFF */
    private String powerStatus;
    /** 联系手机 */
    private String contactMobile;
    /** 备注 */
    private String remark;
    /** 支付时间 */
    private LocalDateTime paidAt;
    /** 取消时间 */
    private LocalDateTime cancelAt;
    /** 开始使用时间 */
    private LocalDateTime startUseAt;
    /** 结束使用时间 */
    private LocalDateTime endUseAt;
    /** 支付截止时间 */
    private LocalDateTime payExpireAt;
    /** 取消原因 */
    private String cancelReason;

}
