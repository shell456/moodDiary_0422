package com.example.diary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication 是一个组合注解，常见可理解为：
// 1) @SpringBootConfiguration: 这是一个配置类
// 2) @EnableAutoConfiguration: 启用自动配置（根据依赖自动装配 Bean）
// 3) @ComponentScan: 扫描当前包及子包中的组件（Controller/Service/Repository）
@SpringBootApplication
public class DiaryApplication {

    public static void main(String[] args) {
        // SpringApplication.run: 启动 Spring Boot 应用
        SpringApplication.run(DiaryApplication.class, args);
    }
}
