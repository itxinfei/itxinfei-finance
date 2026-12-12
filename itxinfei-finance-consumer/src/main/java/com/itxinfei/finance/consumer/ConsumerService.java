package com.itxinfei.finance.consumer;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 用户中心微服务
 */
@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.itxinfei.finance.consumer.mapper")
@EnableFeignClients(basePackages = {"com.itxinfei.finance.consumer.agent"})
public class ConsumerService {
    public static void main(String[] args) {
        SpringApplication.run(ConsumerService.class, args);
    }
}