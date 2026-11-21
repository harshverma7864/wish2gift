package com.giftwish.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * GiftWish Payment Service - Main Application.
 * Handles Razorpay payment integration.
 */
@SpringBootApplication(scanBasePackages = {"com.giftwish.payment", "com.giftwish.common"})
@EnableJpaAuditing
public class PaymentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
