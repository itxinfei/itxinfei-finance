package com.itxinfei.xfjr.transaction;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 交易中心
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"com.itxinfei.xfjr.transaction.agent"})
public class TransactionService {
    public static void main(String[] args) {
        SpringApplication.run(TransactionService.class, args);
    }
}

