package com.giftwish.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown for invalid request data.
 * HTTP Status: 400 Bad Request
 */
public class BadRequestException extends GiftWishException {
    
    public BadRequestException(String message, String messageHindi) {
        super(message, messageHindi, HttpStatus.BAD_REQUEST, "BAD_REQUEST");
    }
    
    public BadRequestException(String message, String messageHindi, String errorCode) {
        super(message, messageHindi, HttpStatus.BAD_REQUEST, errorCode);
    }
}
