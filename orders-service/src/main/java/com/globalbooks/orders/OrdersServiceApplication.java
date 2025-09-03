package com.globalbooks.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Main Spring Boot application class for OrdersService
 */
@SpringBootApplication
@EnableFeignClients
public class OrdersServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(OrdersServiceApplication.class, args);
    }
} 