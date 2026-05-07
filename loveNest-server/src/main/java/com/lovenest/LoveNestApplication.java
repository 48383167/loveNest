package com.lovenest;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.lovenest.mapper")
public class LoveNestApplication {
    public static void main(String[] args) {
        SpringApplication.run(LoveNestApplication.class, args);
    }
}
