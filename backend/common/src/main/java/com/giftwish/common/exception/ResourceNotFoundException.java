package com.giftwish.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when a requested resource is not found.
 * HTTP Status: 404 Not Found
 */
public class ResourceNotFoundException extends GiftWishException {
    
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(
            String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue),
            String.format("%s नहीं मिला %s: '%s' के साथ", resourceName, fieldName, fieldValue),
            HttpStatus.NOT_FOUND,
            "RESOURCE_NOT_FOUND"
        );
    }
    
    public ResourceNotFoundException(String message, String messageHindi) {
        super(message, messageHindi, HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND");
    }
}
