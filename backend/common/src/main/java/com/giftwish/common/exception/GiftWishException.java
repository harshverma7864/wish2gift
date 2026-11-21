package com.giftwish.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base exception class for all GiftWish application exceptions.
 * Provides standardized error handling with HTTP status and bilingual messages.
 */
@Getter
public class GiftWishException extends RuntimeException {
    
    private final HttpStatus status;
    private final String errorCode;
    private final String messageHindi;
    
    public GiftWishException(String message, String messageHindi, HttpStatus status, String errorCode) {
        super(message);
        this.messageHindi = messageHindi;
        this.status = status;
        this.errorCode = errorCode;
    }
    
    public GiftWishException(String message, String messageHindi, HttpStatus status, String errorCode, Throwable cause) {
        super(message, cause);
        this.messageHindi = messageHindi;
        this.status = status;
        this.errorCode = errorCode;
    }
}
