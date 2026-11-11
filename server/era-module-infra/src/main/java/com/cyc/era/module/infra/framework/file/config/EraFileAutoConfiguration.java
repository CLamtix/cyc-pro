package com.cyc.era.module.infra.framework.file.config;

import com.cyc.era.module.infra.framework.file.core.client.FileClientFactory;
import com.cyc.era.module.infra.framework.file.core.client.FileClientFactoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 文件配置类
 *
 * @author era
 */
@Configuration(proxyBeanMethods = false)
public class EraFileAutoConfiguration {

    @Bean
    public FileClientFactory fileClientFactory() {
        return new FileClientFactoryImpl();
    }

}
