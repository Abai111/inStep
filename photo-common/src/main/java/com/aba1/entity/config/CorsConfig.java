package com.aba1.entity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")          // 所有接口
                        .allowedOriginPatterns("*") // 或写具体域名
                        .allowedMethods("*")        // GET/POST/PUT/DELETE/OPTIONS
                        .allowedHeaders("*")        // 任意头
                        .allowCredentials(true)     // 带 Cookie
                        .maxAge(3600);              // 1 h 内不再发预检
            }
        };
    }
}