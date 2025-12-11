package com.aba1.photoweb;

import com.aba1.config.AlipayConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.aba1")
@MapperScan(basePackages = {"com.aba1.mappers"})
@EnableScheduling
@EnableAsync
@EnableConfigurationProperties(AlipayConfig.class)
public class PhotoWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(PhotoWebApplication.class, args);
    }

}
