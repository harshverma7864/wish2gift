package com.giftwish.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when user is not authenticated.
 * HTTP Status: 401 Unauthorized
 */
public class UnauthorizedException extends GiftWishException {
    
    public UnauthorizedException(String message, String messageHindi) {
        super(message, messageHindi, HttpStatus.UNAUTHORIZED, "UNAUTHORIZED");
    }
    
    public UnauthorizedException() {
        super(
            "Authentication required. Please login.",
            "प्रमाणीकरण आवश्यक है। कृपया लॉगिन करें।",
            HttpStatus.UNAUTHORIZED,
            "UNAUTHORIZED"
        );
    }
}
