package com.aba1.entity.config;

import com.alibaba.qlexpress4.Express4Runner;
import com.alibaba.qlexpress4.InitOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QLExpressConfig {
    @Bean
    public Express4Runner expressRunner() {
        return new Express4Runner(InitOptions.DEFAULT_OPTIONS);
    }
}
