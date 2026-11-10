package cn.iocoder.era.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 项目的启动类
 */
@SpringBootApplication(scanBasePackages = {
        "${era.info.base-package}.server",
        "${era.info.base-package}.module"})
public class EraServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EraServerApplication.class, args);
    }

}
