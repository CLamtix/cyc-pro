package cn.iocoder.era.framework.tracer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Tracer 配置类
 *
 * @author 麻薯
 */
@ConfigurationProperties("era.tracer")
@Data
public class TracerProperties {
}
