package com.dealership.service;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.dealership.service.mapper")
public class ServiceWorkorderApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceWorkorderApplication.class, args);
    }
}
