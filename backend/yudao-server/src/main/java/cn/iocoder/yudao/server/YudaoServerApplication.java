package cn.iocoder.yudao.server;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 项目的启动类
 */
@SpringBootApplication(scanBasePackages = {
        "${yudao.info.base-package}.server",
        "${yudao.info.base-package}.module"})
@Slf4j
public class YudaoServerApplication {

    public static void main(String[] args) {
        log.info("开始部署!");

        SpringApplication.run(YudaoServerApplication.class, args);

    }

}
