package com.itxinfei.finance.depository;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 心飞银行存管系统
 */
@SpringBootApplication
@MapperScan("com.itxinfei.finance.depository.mapper")
public class DepositoryServer {
    public static void main(String[] args) {
        SpringApplication.run(DepositoryServer.class, args);
    }
}
