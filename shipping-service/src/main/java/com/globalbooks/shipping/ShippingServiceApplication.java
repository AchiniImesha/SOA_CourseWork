package com.globalbooks.shipping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * GlobalBooks Shipping Service - Main Application Class
 * 
 * This service handles shipping operations including:
 * - Shipment creation and tracking
 * - Carrier integration
 * - Delivery status updates
 * - Shipping cost calculations
 * - Route optimization
 * 
 * @author GlobalBooks Development Team
 * @version 1.0.0
 * @since 2025-08-10
 */
@SpringBootApplication
@EnableFeignClients
@EnableAsync
@EnableScheduling
public class ShippingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShippingServiceApplication.class, args);
    }
} 