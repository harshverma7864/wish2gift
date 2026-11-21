package com.giftwish.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

/**
 * Request DTO for sending notifications.
 * नोटिफिकेशन भेजने के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendNotificationRequest {
    
    @NotBlank(message = "Template code is required")
    private String templateCode;  // "EVENT_INVITATION", "CONTRIBUTION_RECEIVED"
    
    @NotBlank(message = "Recipient email is required")
    @Email(message = "Invalid email format")
    private String recipientEmail;
    
    private String recipientPhone;
    
    private String recipientName;
    
    @Builder.Default
    private String language = "en";  // "en" or "hi"
    
    // Context for template variables
    private Map<String, Object> templateVariables;
    
    // What triggered this notification
    private UUID eventId;
    private String triggerType;
    private UUID triggerId;
    
    // Options
    @Builder.Default
    private boolean sendEmail = true;
    
    @Builder.Default
    private boolean sendSms = false;
}
