package cn.iocoder.yudao.module.booking.framework.web.config;

import cn.iocoder.yudao.module.booking.framework.config.BookingIotProperties;
import cn.iocoder.yudao.module.booking.framework.config.BookingOrderProperties;
import cn.iocoder.yudao.module.booking.framework.config.BookingPointProperties;
import cn.iocoder.yudao.module.booking.framework.config.BookingSmsProperties;
import cn.iocoder.yudao.module.booking.framework.config.BookingWxPayProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Booking 模块 Web 配置：启用异步执行。
 * <p>
 * 定时任务由框架层 {@code YudaoJobAutoConfiguration} 按 {@code spring.task.scheduling.enabled} 开关启用；
 * 异步由 {@code YudaoAsyncAutoConfiguration} 全局启用。
 */
@Configuration
@EnableAsync
@EnableConfigurationProperties({
        BookingOrderProperties.class,
        BookingWxPayProperties.class,
        BookingIotProperties.class,
        BookingPointProperties.class,
        BookingSmsProperties.class})
public class BookingWebConfiguration {
}
