package com.barca;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.barca.mapper")
@SpringBootApplication
public class BarcaApplication {

    public static void main(String[] args) {
        SpringApplication.run(BarcaApplication.class, args);
    }
}
