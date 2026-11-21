package com.giftwish.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Standard API response wrapper for all endpoints.
 * Provides consistent response structure across all microservices.
 * 
 * @param <T> Type of response data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    private boolean success;
    private String message;
    private String messageHindi; // Hindi translation for Indian users
    private T data;
    private ErrorDetails error;
    
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
    
    // ===== Factory Methods =====
    
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message("Operation successful")
                .messageHindi("ऑपरेशन सफल")
                .data(data)
                .build();
    }
    
    public static <T> ApiResponse<T> success(T data, String message, String messageHindi) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .messageHindi(messageHindi)
                .data(data)
                .build();
    }
    
    public static <T> ApiResponse<T> created(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message("Created successfully")
                .messageHindi("सफलतापूर्वक बनाया गया")
                .data(data)
                .build();
    }
    
    public static <T> ApiResponse<T> error(String message, String messageHindi, String errorCode) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .messageHindi(messageHindi)
                .error(ErrorDetails.builder()
                        .code(errorCode)
                        .message(message)
                        .messageHindi(messageHindi)
                        .build())
                .build();
    }
    
    public static <T> ApiResponse<T> error(String message, String messageHindi, String errorCode, String details) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .messageHindi(messageHindi)
                .error(ErrorDetails.builder()
                        .code(errorCode)
                        .message(message)
                        .messageHindi(messageHindi)
                        .details(details)
                        .build())
                .build();
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorDetails {
        private String code;
        private String message;
        private String messageHindi;
        private String details;
        private String field; // For validation errors
    }
}
