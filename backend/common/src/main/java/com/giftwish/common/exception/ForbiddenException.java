package com.giftwish.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when user doesn't have permission to access a resource.
 * HTTP Status: 403 Forbidden
 */
public class ForbiddenException extends GiftWishException {
    
    public ForbiddenException(String message, String messageHindi) {
        super(message, messageHindi, HttpStatus.FORBIDDEN, "FORBIDDEN");
    }
    
    public ForbiddenException() {
        super(
            "You don't have permission to perform this action.",
            "आपको यह कार्रवाई करने की अनुमति नहीं है।",
            HttpStatus.FORBIDDEN,
            "FORBIDDEN"
        );
    }
}
