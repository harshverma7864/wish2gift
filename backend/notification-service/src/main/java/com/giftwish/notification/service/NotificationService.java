package com.giftwish.notification.service;

import com.giftwish.common.dto.PagedResponse;
import com.giftwish.common.exception.ResourceNotFoundException;
import com.giftwish.notification.dto.NotificationResponse;
import com.giftwish.notification.dto.SendNotificationRequest;
import com.giftwish.notification.entity.NotificationLog;
import com.giftwish.notification.entity.NotificationTemplate;
import com.giftwish.notification.repository.NotificationLogRepository;
import com.giftwish.notification.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for managing notifications.
 * नोटिफिकेशन प्रबंधन के लिए सेवा
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationTemplateRepository templateRepository;
    private final NotificationLogRepository logRepository;
    private final EmailService emailService;
    
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{(\\w+)\\}\\}");
    
    /**
     * Send a notification using a template.
     * टेम्पलेट का उपयोग करके नोटिफिकेशन भेजें
     */
    @Transactional
    public NotificationResponse sendNotification(SendNotificationRequest request) {
        log.info("Sending notification: {} to {}", request.getTemplateCode(), request.getRecipientEmail());
        
        // Find template
        NotificationTemplate template = templateRepository.findByTemplateCodeAndIsActiveTrue(request.getTemplateCode())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Template not found: " + request.getTemplateCode(),
                        "टेम्पलेट नहीं मिला: " + request.getTemplateCode()
                ));
        
        // Determine language
        boolean isHindi = "hi".equalsIgnoreCase(request.getLanguage());
        
        // Get content based on language
        String subject = isHindi && template.getSubjectHindi() != null 
                ? template.getSubjectHindi() : template.getSubject();
        String body = isHindi && template.getBodyHtmlHindi() != null 
                ? template.getBodyHtmlHindi() : template.getBodyHtml();
        
        // Replace template variables
        if (request.getTemplateVariables() != null) {
            subject = replaceVariables(subject, request.getTemplateVariables());
            body = replaceVariables(body, request.getTemplateVariables());
        }
        
        // Create log entry
        NotificationLog notificationLog = emailService.createLog(
                request.getRecipientEmail(),
                request.getRecipientName(),
                subject,
                body,
                request.getTemplateCode(),
                request.getEventId(),
                request.getTriggerType(),
                request.getTriggerId(),
                request.getLanguage()
        );
        
        // Send email asynchronously
        if (request.isSendEmail()) {
            emailService.sendEmail(notificationLog.getId(), request.getRecipientEmail(), subject, body);
        }
        
        // TODO: Send SMS if requested
        // if (request.isSendSms() && request.getRecipientPhone() != null) {
        //     smsService.sendSms(...)
        // }
        
        return NotificationResponse.fromEntity(notificationLog);
    }
    
    /**
     * Get notification logs by event.
     * इवेंट द्वारा नोटिफिकेशन लॉग प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PagedResponse<NotificationResponse> getNotificationsByEvent(UUID eventId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationLog> logs = logRepository.findByEventIdOrderByCreatedAtDesc(eventId, pageable);
        
        List<NotificationResponse> content = logs.getContent().stream()
                .map(NotificationResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, logs.getTotalElements());
    }
    
    /**
     * Get notification logs by recipient.
     * प्राप्तकर्ता द्वारा नोटिफिकेशन लॉग प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PagedResponse<NotificationResponse> getNotificationsByRecipient(String email, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationLog> logs = logRepository.findByRecipientEmailOrderByCreatedAtDesc(email, pageable);
        
        List<NotificationResponse> content = logs.getContent().stream()
                .map(NotificationResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, logs.getTotalElements());
    }
    
    /**
     * Retry failed notifications.
     * विफल नोटिफिकेशन का पुनः प्रयास करें
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    @Transactional
    public void retryFailedNotifications() {
        Pageable pageable = PageRequest.of(0, 50);
        List<NotificationLog> pendingRetries = logRepository.findPendingRetries(pageable);
        
        for (NotificationLog notification : pendingRetries) {
            log.info("Retrying notification: {}", notification.getId());
            
            emailService.sendEmail(
                    notification.getId(),
                    notification.getRecipientEmail(),
                    notification.getSubject(),
                    notification.getBody()
            );
        }
        
        if (!pendingRetries.isEmpty()) {
            log.info("Retried {} failed notifications", pendingRetries.size());
        }
    }
    
    // ===== Predefined notification methods =====
    
    /**
     * Send event invitation.
     * इवेंट निमंत्रण भेजें
     */
    public NotificationResponse sendEventInvitation(UUID eventId, String guestEmail, String guestName,
                                                     String eventTitle, String eventDate, 
                                                     String hostNames, String invitationCode, String language) {
        SendNotificationRequest request = SendNotificationRequest.builder()
                .templateCode("EVENT_INVITATION")
                .recipientEmail(guestEmail)
                .recipientName(guestName)
                .language(language)
                .eventId(eventId)
                .triggerType("INVITATION")
                .templateVariables(Map.of(
                        "guestName", guestName,
                        "eventTitle", eventTitle,
                        "eventDate", eventDate,
                        "hostNames", hostNames,
                        "invitationCode", invitationCode,
                        "rsvpLink", "https://giftwish.in/rsvp/" + invitationCode
                ))
                .build();
        
        return sendNotification(request);
    }
    
    /**
     * Send contribution received notification to host.
     * होस्ट को योगदान प्राप्त नोटिफिकेशन भेजें
     */
    public NotificationResponse sendContributionReceived(UUID eventId, UUID contributionId,
                                                          String hostEmail, String hostName,
                                                          String guestName, String fundName,
                                                          String amount, String message, String language) {
        SendNotificationRequest request = SendNotificationRequest.builder()
                .templateCode("CONTRIBUTION_RECEIVED")
                .recipientEmail(hostEmail)
                .recipientName(hostName)
                .language(language)
                .eventId(eventId)
                .triggerType("CONTRIBUTION")
                .triggerId(contributionId)
                .templateVariables(Map.of(
                        "hostName", hostName,
                        "guestName", guestName,
                        "fundName", fundName,
                        "amount", amount,
                        "message", message != null ? message : ""
                ))
                .build();
        
        return sendNotification(request);
    }
    
    /**
     * Send thank you notification to contributor.
     * योगदानकर्ता को धन्यवाद नोटिफिकेशन भेजें
     */
    public NotificationResponse sendThankYou(UUID eventId, UUID contributionId,
                                              String guestEmail, String guestName,
                                              String hostNames, String fundName,
                                              String amount, String thankYouMessage, String language) {
        SendNotificationRequest request = SendNotificationRequest.builder()
                .templateCode("THANK_YOU")
                .recipientEmail(guestEmail)
                .recipientName(guestName)
                .language(language)
                .eventId(eventId)
                .triggerType("THANK_YOU")
                .triggerId(contributionId)
                .templateVariables(Map.of(
                        "guestName", guestName,
                        "hostNames", hostNames,
                        "fundName", fundName,
                        "amount", amount,
                        "thankYouMessage", thankYouMessage != null ? thankYouMessage : ""
                ))
                .build();
        
        return sendNotification(request);
    }
    
    /**
     * Send RSVP confirmation.
     * RSVP पुष्टि भेजें
     */
    public NotificationResponse sendRsvpConfirmation(UUID eventId, String guestEmail, String guestName,
                                                      String eventTitle, String eventDate,
                                                      String venueName, String rsvpStatus, String language) {
        SendNotificationRequest request = SendNotificationRequest.builder()
                .templateCode("RSVP_CONFIRMATION")
                .recipientEmail(guestEmail)
                .recipientName(guestName)
                .language(language)
                .eventId(eventId)
                .triggerType("RSVP")
                .templateVariables(Map.of(
                        "guestName", guestName,
                        "eventTitle", eventTitle,
                        "eventDate", eventDate,
                        "venueName", venueName,
                        "rsvpStatus", rsvpStatus
                ))
                .build();
        
        return sendNotification(request);
    }
    
    // ===== Helper Methods =====
    
    private String replaceVariables(String template, Map<String, Object> variables) {
        if (template == null || variables == null) return template;
        
        StringBuffer result = new StringBuffer();
        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        
        while (matcher.find()) {
            String variableName = matcher.group(1);
            Object value = variables.get(variableName);
            String replacement = value != null ? Matcher.quoteReplacement(value.toString()) : "";
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);
        
        return result.toString();
    }
}
