package cn.iocoder.yudao.module.booking.framework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 积分规则：抵扣汇率、上限、消费赠送
 */
@ConfigurationProperties(prefix = "booking.point")
@Data
public class BookingPointProperties {

    /**
     * 1 积分抵扣多少分，默认 1（1 积分 = 1 分）
     */
    private int fenPerPoint = 1;

    /**
     * 积分抵扣占应付（折后）的上限基点，10000=100%
     */
    private int maxDeductBp = 10000;

    /**
     * 实付多少分赠送 1 积分，默认 100（1 元 = 1 积分）
     */
    private int rewardFenPerPoint = 100;

}
