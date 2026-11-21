package com.giftwish.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Kafka event for notification requests.
 * Consumed by notification-service to send emails/SMS.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEvent {
    
    private UUID eventId;
    private NotificationType notificationType;
    private NotificationChannel channel;
    
    // Recipient
    private UUID userId;
    private String recipientEmail;
    private String recipientPhone;
    private String recipientName;
    private String preferredLanguage;  // "en" or "hi"
    
    // Template
    private String templateId;
    private Map<String, Object> templateData;
    
    // Email specific
    private String subject;
    private String subjectHindi;
    
    // Priority
    private Priority priority;
    
    // Timestamps
    private LocalDateTime scheduledAt;  // null for immediate
    private LocalDateTime createdAt;
    
    public enum NotificationType {
        // Authentication
        WELCOME_EMAIL,
        EMAIL_VERIFICATION,
        PASSWORD_RESET,
        LOGIN_OTP,
        
        // Event
        EVENT_CREATED,
        EVENT_INVITATION,
        EVENT_REMINDER,
        
        // Gift/Fund
        GIFT_RESERVED,
        GIFT_UNRESERVED,
        CONTRIBUTION_RECEIVED,
        FUND_MILESTONE,
        FUND_TARGET_REACHED,
        
        // Payment
        PAYMENT_SUCCESS,
        PAYMENT_FAILED,
        REFUND_INITIATED,
        REFUND_COMPLETED,
        PAYOUT_COMPLETED,
        
        // Thank You
        THANK_YOU_REMINDER
    }
    
    public enum NotificationChannel {
        EMAIL,
        SMS,
        PUSH,
        IN_APP
    }
    
    public enum Priority {
        LOW,      // Can be batched
        NORMAL,   // Send within minutes
        HIGH,     // Send immediately
        CRITICAL  // OTPs, payment confirmations
    }
}
