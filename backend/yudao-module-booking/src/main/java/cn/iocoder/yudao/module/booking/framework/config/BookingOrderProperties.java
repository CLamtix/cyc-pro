package cn.iocoder.yudao.module.booking.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 订单相关配置
 */
@ConfigurationProperties(prefix = "booking.order")
@Data
public class BookingOrderProperties {

    /**
     * 待支付超时分钟数，默认 15
     */
    private int payExpireMinutes = 15;

}
