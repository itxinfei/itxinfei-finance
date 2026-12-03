package com.itxinfei.xfjr.file;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan("com.itxinfei.xfjr.file.mapper")
public class FileService {
    public static void main(String[] args) {
        SpringApplication.run(FileService.class, args);
    }
}
