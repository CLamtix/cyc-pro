package cn.iocoder.yudao.module.booking.app.service.payment.wx;

import lombok.Data;

/**
 * 微信 JSAPI 预支付结果（含小程序调起参数）
 */
@Data
public class WxPayJsapiPrepayResp {

    private String prepayId;
    private String timeStamp;
    private String nonceStr;
    private String packageValue;
    private String signType;
    private String paySign;

}
