package com.giftwish.common.constant;

import java.math.BigDecimal;

/**
 * Application-wide constants.
 * Centralized configuration values used across microservices.
 */
public final class AppConstants {
    
    private AppConstants() {
        // Utility class - prevent instantiation
    }
    
    // ===== Pagination =====
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    public static final String DEFAULT_SORT_BY = "createdAt";
    public static final String DEFAULT_SORT_DIRECTION = "desc";
    
    // ===== Currency =====
    public static final String DEFAULT_CURRENCY = "INR";
    public static final String CURRENCY_SYMBOL = "₹";
    
    // ===== Fees (as percentages) =====
    public static final BigDecimal PLATFORM_FEE_PERCENTAGE = new BigDecimal("2.5");  // 2.5%
    public static final BigDecimal GATEWAY_FEE_PERCENTAGE = new BigDecimal("2.0");   // 2% (varies by method)
    public static final BigDecimal UPI_FEE_PERCENTAGE = BigDecimal.ZERO;             // Free for UPI < ₹2000
    public static final BigDecimal GST_PERCENTAGE = new BigDecimal("18.0");          // 18% GST on fees
    
    // ===== Fund Limits =====
    public static final BigDecimal MIN_CONTRIBUTION_AMOUNT = new BigDecimal("100");  // ₹100 minimum
    public static final BigDecimal DEFAULT_MIN_CONTRIBUTION = new BigDecimal("500"); // Default ₹500
    public static final BigDecimal MAX_FUND_TARGET = new BigDecimal("10000000");     // ₹1 Crore max
    
    // ===== Timeouts (in minutes) =====
    public static final int PAYMENT_ORDER_EXPIRY = 30;      // Payment order expires in 30 mins
    public static final int OTP_EXPIRY = 10;                // OTP valid for 10 mins
    public static final int EMAIL_VERIFICATION_EXPIRY = 1440; // 24 hours
    public static final int PASSWORD_RESET_EXPIRY = 60;     // 1 hour
    
    // ===== Rate Limits =====
    public static final int MAX_EVENTS_PER_USER = 10;
    public static final int MAX_ITEMS_PER_WISHLIST = 100;
    public static final int MAX_FUNDS_PER_EVENT = 10;
    public static final int MAX_INVITES_PER_BATCH = 100;
    
    // ===== File Upload =====
    public static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;  // 5MB
    public static final String[] ALLOWED_IMAGE_TYPES = {"image/jpeg", "image/png", "image/webp"};
    
    // ===== Validation Patterns =====
    public static final String PHONE_REGEX = "^[6-9]\\d{9}$";  // Indian mobile numbers
    public static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";
    public static final String PASSWORD_REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+$).{8,}$";
    
    // ===== Languages =====
    public static final String LANG_ENGLISH = "en";
    public static final String LANG_HINDI = "hi";
    public static final String DEFAULT_LANGUAGE = LANG_ENGLISH;
    
    // ===== Fund Milestones =====
    public static final int[] FUND_MILESTONES = {25, 50, 75, 100};
    
    // ===== Cache Keys =====
    public static final String CACHE_USER_PREFIX = "user:";
    public static final String CACHE_EVENT_PREFIX = "event:";
    public static final String CACHE_FUND_PREFIX = "fund:";
    public static final String CACHE_OTP_PREFIX = "otp:";
    public static final String CACHE_RATE_LIMIT_PREFIX = "ratelimit:";
    
    // ===== Cache TTL (in seconds) =====
    public static final int CACHE_TTL_SHORT = 300;      // 5 minutes
    public static final int CACHE_TTL_MEDIUM = 3600;    // 1 hour
    public static final int CACHE_TTL_LONG = 86400;     // 24 hours
}
