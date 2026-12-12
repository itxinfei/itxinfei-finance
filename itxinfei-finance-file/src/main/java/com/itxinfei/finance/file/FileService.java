package com.itxinfei.finance.file;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.itxinfei.finance.file.mapper")
public class FileService {
    public static void main(String[] args) {
        SpringApplication.run(FileService.class, args);
    }
}
