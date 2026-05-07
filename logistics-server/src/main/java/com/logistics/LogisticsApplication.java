package com.logistics;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 物流跟踪系统启动类 (Logistics Tracking System)
 */
@SpringBootApplication
@EnableTransactionManagement
@EnableAsync
@MapperScan("com.logistics.mapper")
public class LogisticsApplication {

    public static void main(String[] args) {
        SpringApplication.run(LogisticsApplication.class, args);
        System.out.println("=================================================");
        System.out.println("  基于SpringBoot的电商行业订单物流跟踪系统 启动成功  ");
        System.out.println("  后端接口服务已就绪：http://localhost:8080/api  ");
        System.out.println("=================================================");
    }
}
