package com.meishi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.meishi.mapper")
public class MeishiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeishiApplication.class, args);
    }
}
