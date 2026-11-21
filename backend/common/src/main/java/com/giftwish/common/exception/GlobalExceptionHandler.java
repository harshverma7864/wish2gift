package com.giftwish.common.exception;

import com.giftwish.common.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for all microservices.
 * Provides consistent error responses across the platform.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * Handle custom GiftWish exceptions
     */
    @ExceptionHandler(GiftWishException.class)
    public ResponseEntity<ApiResponse<Void>> handleGiftWishException(GiftWishException ex) {
        log.error("GiftWish exception: {} - {}", ex.getErrorCode(), ex.getMessage(), ex);
        
        ApiResponse<Void> response = ApiResponse.error(
            ex.getMessage(),
            ex.getMessageHindi(),
            ex.getErrorCode()
        );
        
        return new ResponseEntity<>(response, ex.getStatus());
    }
    
    /**
     * Handle validation errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(
            MethodArgumentNotValidException ex) {
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        log.warn("Validation failed: {}", errors);
        
        ApiResponse<Map<String, String>> response = ApiResponse.<Map<String, String>>builder()
                .success(false)
                .message("Validation failed. Please check the input fields.")
                .messageHindi("सत्यापन विफल। कृपया इनपुट फ़ील्ड जांचें।")
                .data(errors)
                .error(ApiResponse.ErrorDetails.builder()
                        .code("VALIDATION_ERROR")
                        .message("Invalid input data")
                        .messageHindi("अमान्य इनपुट डेटा")
                        .build())
                .build();
        
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle unexpected exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        log.error("Unexpected error occurred", ex);
        
        ApiResponse<Void> response = ApiResponse.error(
            "An unexpected error occurred. Please try again later.",
            "एक अप्रत्याशित त्रुटि हुई। कृपया बाद में पुनः प्रयास करें।",
            "INTERNAL_SERVER_ERROR"
        );
        
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
