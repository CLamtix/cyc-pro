package cn.iocoder.yudao.framework.web.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务 Configuration
 * <p>
 * 与 {@code spring.task.scheduling.enabled} 联动：仅在该属性为 true 时注册 {@link EnableScheduling}，
 * 否则 {@code @Scheduled} 不会自动触发（管理端仍可经 {@code ScheduledJobController} 手动执行）。
 */
@AutoConfiguration
@EnableScheduling
@ConditionalOnProperty(prefix = "spring.task.scheduling", name = "enabled", havingValue = "true", matchIfMissing = true)
public class YudaoJobAutoConfiguration {
}
