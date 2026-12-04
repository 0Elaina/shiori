package com.nep.shiori;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Shiori 平台后端启动入口
 */
@EnableScheduling
@SpringBootApplication
public class ShioriApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShioriApplication.class, args);
    }
}
