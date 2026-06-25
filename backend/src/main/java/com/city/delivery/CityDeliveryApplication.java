package com.city.delivery;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.city.delivery.mapper")
@EnableScheduling
@EnableAsync
public class CityDeliveryApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CityDeliveryApplication.class, args);
    }
}