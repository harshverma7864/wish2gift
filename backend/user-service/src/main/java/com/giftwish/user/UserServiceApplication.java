package com.giftwish.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * GiftWish User Service - Main Application.
 * Handles authentication, authorization, and user management.
 * 
 * Features:
 * - User registration and login
 * - JWT-based authentication
 * - Email/Phone verification
 * - Password reset
 * - Profile management
 * - Role-based access control (HOST, GUEST, ADMIN)
 */
@SpringBootApplication(scanBasePackages = {"com.giftwish.user", "com.giftwish.common"})
@EnableJpaAuditing
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
