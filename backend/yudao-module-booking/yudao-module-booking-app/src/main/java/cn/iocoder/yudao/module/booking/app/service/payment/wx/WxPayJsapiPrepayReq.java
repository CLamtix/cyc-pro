package cn.iocoder.yudao.module.booking.app.service.payment.wx;

import lombok.Data;

/**
 * 微信 JSAPI 统一下单请求
 */
@Data
public class WxPayJsapiPrepayReq {

    /** 小程序 appId */
    private String appId;
    /** 商户号 */
    private String mchId;
    /** 商品描述 */
    private String description;
    /** 商户支付单号 */
    private String payNo;
    /** 金额（分） */
    private Integer amountFen;
    /** 用户 openid */
    private String openid;
    /** 支付回调 URL */
    private String notifyUrl;

}
