package com.demo.ss20_b5;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class Ss20B5Application {

    public static void main(String[] args) {
        SpringApplication.run(Ss20B5Application.class, args);
    }

}
