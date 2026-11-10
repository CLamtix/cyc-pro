package cn.iocoder.yudao.module.booking.app.service.payment.wx;

/**
 * 微信支付客户端：JSAPI 下单与回调验签
 */
public interface WxPayClient {

    /**
     * JSAPI 统一下单并生成小程序调起参数
     *
     * @param req 下单请求
     * @return 预支付结果
     */
    WxPayJsapiPrepayResp jsapiPrepay(WxPayJsapiPrepayReq req);

    /**
     * 解析并校验支付回调
     *
     * @param timestamp  Wechatpay-Timestamp
     * @param nonce      Wechatpay-Nonce
     * @param serial     Wechatpay-Serial
     * @param signature  Wechatpay-Signature
     * @param body       请求体
     * @return 解析结果
     */
    WxPayNotifyResult parsePayNotify(String timestamp, String nonce, String serial, String signature, String body);

    /**
     * 解析退款回调（本批仅占位验签/解密）
     *
     * @param timestamp Wechatpay-Timestamp
     * @param nonce     Wechatpay-Nonce
     * @param serial    Wechatpay-Serial
     * @param signature Wechatpay-Signature
     * @param body      请求体
     * @return 原文（供后续批次使用）
     */
    String parseRefundNotify(String timestamp, String nonce, String serial, String signature, String body);

}
