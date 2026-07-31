package com.cyc.framework.tracer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Tracer 配置类
 *
 * @author 麻薯
 */
@ConfigurationProperties("cyc.tracer")
@Data
public class TracerProperties {
}
