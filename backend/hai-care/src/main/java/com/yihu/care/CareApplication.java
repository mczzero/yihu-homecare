package com.yihu.care;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@MapperScan("com.yihu.care.mapper")
@EnableFeignClients(basePackages = "com.yihu.care.client")
public class CareApplication {
    public static void main(String[] args) {
        SpringApplication.run(CareApplication.class, args);
    }
}
