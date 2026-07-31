package com.cyc.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 项目的启动类
 */
@SpringBootApplication(scanBasePackages = {"${cyc.info.base-package}.server", "${cyc.info.base-package}.module"})
public class CycServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CycServerApplication.class, args);
    }

}
