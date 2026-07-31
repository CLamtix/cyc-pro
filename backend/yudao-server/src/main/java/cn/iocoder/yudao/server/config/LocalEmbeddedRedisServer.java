package cn.iocoder.yudao.server.config;

import com.github.fppt.jedismock.RedisServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.net.InetAddress;

/**
 * local 环境：在 Redis 客户端 Bean 创建前启动内嵌 Redis（jedis-mock），无需本机单独安装/启动 Redis。
 * <p>
 * 使用 {@link BeanFactoryPostProcessor} 保证早于 Redisson / Lettuce 建连。
 */
@Slf4j
@Component
@Profile("local")
public class LocalEmbeddedRedisServer
        implements BeanFactoryPostProcessor, DisposableBean, PriorityOrdered, EnvironmentAware {

    private Environment environment;
    private RedisServer redisServer;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
        String host = environment.getProperty("spring.data.redis.host", "127.0.0.1");
        int port = environment.getProperty("spring.data.redis.port", Integer.class, 6379);
        try {
            InetAddress bindAddress = InetAddress.getByName(host);
            redisServer = RedisServer.newRedisServer(port, bindAddress).start();
            log.info("[LocalEmbeddedRedisServer] 内嵌 Redis 已启动 {}:{}",
                    redisServer.getHost(), redisServer.getBindPort());
        } catch (Exception ex) {
            // 端口已被占用时，假定本机已有 Redis，跳过内嵌启动
            log.warn("[LocalEmbeddedRedisServer] 无法在 {}:{} 启动内嵌 Redis（可能端口已被占用），将尝试连接已有实例。原因: {}",
                    host, port, ex.getMessage());
        }
    }

    @Override
    public void destroy() throws Exception {
        if (redisServer != null && redisServer.isRunning()) {
            redisServer.stop();
            log.info("[LocalEmbeddedRedisServer] 内嵌 Redis 已停止");
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

}
