package cn.iocoder.yudao.module.booking.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 物联网配置。mock=true 时不请求真实网关，可自动 ACK。
 */
@ConfigurationProperties(prefix = "booking.iot")
@Data
public class BookingIotProperties {

    /**
     * 是否 mock 网关（默认 true）
     */
    private boolean mock = true;
    /**
     * mock 下发成功后是否自动 ACK_OK
     */
    private boolean mockAutoAck = true;
    /**
     * HTTP 网关地址（mock=false 时使用）
     */
    private String httpBaseUrl = "";
    /**
     * 回调验签密钥，HMAC-SHA256(body)
     */
    private String callbackSecret = "dev-iot-secret";
    /**
     * 失败重试上限（不含首次下发）
     */
    private int maxRetry = 3;
    /**
     * SENT 超过该秒数未回执则 TIMEOUT
     */
    private int sentTimeoutSeconds = 60;

}
