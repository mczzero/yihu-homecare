package com.yihu.care.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CareConfig {
    @Bean
    public RequestInterceptor internalKeyInterceptor(@Value("${app.internal-key}") String internalKey) {
        return template -> template.header("X-Internal-Key", internalKey);
    }
}
