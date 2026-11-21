package com.giftwish.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * NotificationTemplate entity - Stores email/SMS templates.
 * नोटिफिकेशन टेम्पलेट इकाई
 */
@Entity
@Table(name = "notification_templates", indexes = {
    @Index(name = "idx_template_code", columnList = "template_code", unique = true),
    @Index(name = "idx_template_type", columnList = "template_type")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationTemplate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "template_code", nullable = false, unique = true, length = 50)
    private String templateCode;  // "EVENT_INVITATION", "CONTRIBUTION_RECEIVED"
    
    @Enumerated(EnumType.STRING)
    @Column(name = "template_type", nullable = false, length = 20)
    private TemplateType templateType;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(length = 500)
    private String description;
    
    // English content
    @Column(nullable = false, length = 200)
    private String subject;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String bodyHtml;
    
    @Column(columnDefinition = "TEXT")
    private String bodyText;  // Plain text fallback
    
    // Hindi content
    @Column(name = "subject_hindi", length = 200)
    private String subjectHindi;
    
    @Column(name = "body_html_hindi", columnDefinition = "TEXT")
    private String bodyHtmlHindi;
    
    @Column(name = "body_text_hindi", columnDefinition = "TEXT")
    private String bodyTextHindi;
    
    // SMS content (short)
    @Column(name = "sms_body", length = 160)
    private String smsBody;
    
    @Column(name = "sms_body_hindi", length = 160)
    private String smsBodyHindi;
    
    @Column(name = "is_active")
    @Builder.Default
    private boolean isActive = true;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum TemplateType {
        EMAIL,
        SMS,
        BOTH
    }
}
