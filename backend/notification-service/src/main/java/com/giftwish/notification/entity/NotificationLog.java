package com.giftwish.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * NotificationLog entity - Tracks sent notifications.
 * भेजे गए नोटिफिकेशन का रिकॉर्ड
 */
@Entity
@Table(name = "notification_logs", indexes = {
    @Index(name = "idx_log_recipient", columnList = "recipient_email"),
    @Index(name = "idx_log_type", columnList = "notification_type"),
    @Index(name = "idx_log_status", columnList = "status"),
    @Index(name = "idx_log_event", columnList = "event_id"),
    @Index(name = "idx_log_created", columnList = "created_at")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // What triggered this notification
    @Column(name = "event_id")
    private UUID eventId;
    
    @Column(name = "trigger_type", length = 50)
    private String triggerType;  // "CONTRIBUTION", "RSVP", "EVENT_PUBLISHED"
    
    @Column(name = "trigger_id")
    private UUID triggerId;  // contribution_id, rsvp_id, etc.
    
    // Template used
    @Column(name = "template_code", length = 50)
    private String templateCode;
    
    // Notification details
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false, length = 20)
    private NotificationType notificationType;
    
    @Column(name = "recipient_email")
    private String recipientEmail;
    
    @Column(name = "recipient_phone", length = 15)
    private String recipientPhone;
    
    @Column(name = "recipient_name", length = 100)
    private String recipientName;
    
    @Column(length = 2)
    @Builder.Default
    private String language = "en";  // "en" or "hi"
    
    // Content sent
    @Column(length = 200)
    private String subject;
    
    @Column(columnDefinition = "TEXT")
    private String body;
    
    // Status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private NotificationStatus status = NotificationStatus.PENDING;
    
    @Column(name = "error_message", length = 500)
    private String errorMessage;
    
    @Column(name = "retry_count")
    @Builder.Default
    private int retryCount = 0;
    
    @Column(name = "max_retries")
    @Builder.Default
    private int maxRetries = 3;
    
    // External IDs
    @Column(name = "external_message_id", length = 100)
    private String externalMessageId;  // From email/SMS provider
    
    // Timestamps
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "sent_at")
    private LocalDateTime sentAt;
    
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    
    @Column(name = "opened_at")
    private LocalDateTime openedAt;  // For email tracking
    
    public enum NotificationType {
        EMAIL,
        SMS,
        PUSH
    }
    
    public enum NotificationStatus {
        PENDING,
        QUEUED,
        SENT,
        DELIVERED,
        FAILED,
        BOUNCED
    }
    
    public boolean canRetry() {
        return retryCount < maxRetries && status == NotificationStatus.FAILED;
    }
}
