package cn.iocoder.yudao.module.booking.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 微信支付配置。mock=true 时不请求微信，便于本地联调。
 */
@ConfigurationProperties(prefix = "booking.wx-pay")
@Data
public class BookingWxPayProperties {

    /**
     * 是否 mock（默认 true）
     */
    private boolean mock = true;
    /**
     * 小程序 appId，空则回退 wx.miniapp.appid
     */
    private String appId;
    /**
     * 平台默认商户号；下单优先用租户 wxMchId
     */
    private String mchId;
    /**
     * APIv3 密钥
     */
    private String apiV3Key;
    /**
     * 商户证书序列号
     */
    private String certSerialNo;
    /**
     * 商户私钥 PEM 文本
     */
    private String privateKeyPem;
    /**
     * 商户私钥文件路径（PEM）
     */
    private String privateKeyPath;
    /**
     * 微信支付平台公钥 PEM（验签，可选）
     */
    private String platformPublicKeyPem;
    /**
     * 支付回调完整 URL
     */
    private String notifyUrl;
    /**
     * 退款回调完整 URL
     */
    private String refundNotifyUrl;

}
