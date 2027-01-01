package com.itxinfei.finance.depository;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 存管代理
 *
 * @author itxinfei（心飞为你飞）
 */
@SpringBootApplication(scanBasePackages = {"com.itxinfei.finance.depository"})
@EnableDiscoveryClient
@EnableTransactionManagement
public class DepositoryAgentService {
    public static void main(String[] args) {
        SpringApplication.run(DepositoryAgentService.class, args);
    }
}
