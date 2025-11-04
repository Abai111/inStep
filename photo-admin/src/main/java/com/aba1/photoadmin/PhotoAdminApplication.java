package com.aba1.photoadmin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.aba1")
@MapperScan(basePackages = {"com.aba1.mappers"})
@EnableScheduling
public class PhotoAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(PhotoAdminApplication.class, args);
    }

}
