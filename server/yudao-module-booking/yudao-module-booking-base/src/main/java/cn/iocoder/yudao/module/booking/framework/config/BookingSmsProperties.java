package cn.iocoder.yudao.module.booking.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 业务短信：频控与失败重试（验证码频控仍走 SmsCodeService）
 */
@ConfigurationProperties(prefix = "booking.sms")
@Data
public class BookingSmsProperties {

    /**
     * 同一手机号同一模板最短间隔秒数
     */
    private int freqSeconds = 60;

    /**
     * system_sms_log 失败重试上限
     */
    private int maxRetry = 3;

    /**
     * INIT 超过该秒数仍未发出则重试
     */
    private int retryInitSeconds = 120;

}
