package com.giftwish.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * GiftWish Notification Service - Main Application.
 * Handles email and SMS notifications.
 */
@SpringBootApplication(scanBasePackages = {"com.giftwish.notification", "com.giftwish.common"})
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
