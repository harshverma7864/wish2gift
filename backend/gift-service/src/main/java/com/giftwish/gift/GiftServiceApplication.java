package com.giftwish.gift;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * GiftWish Gift Service - Main Application.
 * Manages gift reservations and cash funds.
 */
@SpringBootApplication(scanBasePackages = {"com.giftwish.gift", "com.giftwish.common"})
@EnableJpaAuditing
public class GiftServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(GiftServiceApplication.class, args);
    }
}
