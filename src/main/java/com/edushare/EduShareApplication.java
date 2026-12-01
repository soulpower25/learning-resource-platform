package com.edushare;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.edushare.mapper")
public class EduShareApplication {

    public static void main(String[] args) {
        SpringApplication.run(EduShareApplication.class, args);
    }
}
