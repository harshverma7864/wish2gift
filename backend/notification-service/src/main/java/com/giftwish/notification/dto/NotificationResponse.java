package com.giftwish.notification.dto;

import com.giftwish.notification.entity.NotificationLog;
import com.giftwish.notification.entity.NotificationLog.NotificationType;
import com.giftwish.notification.entity.NotificationLog.NotificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for notification details.
 * नोटिफिकेशन विवरण के लिए Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    
    private UUID id;
    private UUID eventId;
    
    private String templateCode;
    private NotificationType notificationType;
    
    private String recipientEmail;
    private String recipientPhone;
    private String recipientName;
    private String language;
    
    private String subject;
    
    private NotificationStatus status;
    private String statusDisplay;
    private String errorMessage;
    
    private int retryCount;
    
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;
    private LocalDateTime deliveredAt;
    
    public static NotificationResponse fromEntity(NotificationLog log) {
        return NotificationResponse.builder()
                .id(log.getId())
                .eventId(log.getEventId())
                .templateCode(log.getTemplateCode())
                .notificationType(log.getNotificationType())
                .recipientEmail(log.getRecipientEmail())
                .recipientPhone(log.getRecipientPhone())
                .recipientName(log.getRecipientName())
                .language(log.getLanguage())
                .subject(log.getSubject())
                .status(log.getStatus())
                .statusDisplay(getStatusDisplay(log.getStatus()))
                .errorMessage(log.getErrorMessage())
                .retryCount(log.getRetryCount())
                .createdAt(log.getCreatedAt())
                .sentAt(log.getSentAt())
                .deliveredAt(log.getDeliveredAt())
                .build();
    }
    
    private static String getStatusDisplay(NotificationStatus status) {
        return switch (status) {
            case PENDING -> "Pending";
            case QUEUED -> "Queued";
            case SENT -> "Sent";
            case DELIVERED -> "Delivered";
            case FAILED -> "Failed";
            case BOUNCED -> "Bounced";
        };
    }
}
