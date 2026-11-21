package com.giftwish.event;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * GiftWish Event Service - Main Application.
 * Manages events (weddings, functions) and wishlists.
 */
@SpringBootApplication(scanBasePackages = {"com.giftwish.event", "com.giftwish.common"})
@EnableJpaAuditing
public class EventServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EventServiceApplication.class, args);
    }
}
