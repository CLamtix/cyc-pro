package cn.iocoder.yudao.module.booking.framework.web.config;

import cn.iocoder.yudao.module.booking.framework.config.BookingIotProperties;
import cn.iocoder.yudao.module.booking.framework.config.BookingOrderProperties;
import cn.iocoder.yudao.module.booking.framework.config.BookingPointProperties;
import cn.iocoder.yudao.module.booking.framework.config.BookingSmsProperties;
import cn.iocoder.yudao.module.booking.framework.config.BookingWxPayProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Booking 模块 Web 配置：启用定时任务与异步执行。
 * <p>
 * 框架层 {@code YudaoJobAutoConfiguration} / {@code YudaoAsyncAutoConfiguration} 已全局启用，
 * 此处显式声明以便 booking 模块独立演进时保持一致。
 */
@Configuration
@EnableScheduling
@EnableAsync
@EnableConfigurationProperties({
        BookingOrderProperties.class,
        BookingWxPayProperties.class,
        BookingIotProperties.class,
        BookingPointProperties.class,
        BookingSmsProperties.class})
public class BookingWebConfiguration {
}
