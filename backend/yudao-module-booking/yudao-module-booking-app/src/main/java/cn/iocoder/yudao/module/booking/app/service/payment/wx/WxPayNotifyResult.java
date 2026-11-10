package cn.iocoder.yudao.module.booking.app.service.payment.wx;

import lombok.Data;

/**
 * 支付回调解析结果
 */
@Data
public class WxPayNotifyResult {

    /** 商户支付单号 out_trade_no */
    private String payNo;
    /** 微信交易号 */
    private String transactionId;
    /** 金额（分） */
    private Integer amountFen;
    /** 是否支付成功 */
    private boolean success;
    /** 原文 */
    private String rawBody;

}
