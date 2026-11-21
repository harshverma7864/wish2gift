package com.giftwish.notification.service;

import com.giftwish.notification.entity.NotificationLog;
import com.giftwish.notification.entity.NotificationLog.NotificationStatus;
import com.giftwish.notification.entity.NotificationLog.NotificationType;
import com.giftwish.notification.repository.NotificationLogRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Service for sending emails.
 * ईमेल भेजने के लिए सेवा
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {
    
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final NotificationLogRepository logRepository;
    
    @Value("${spring.mail.username:noreply@giftwish.in}")
    private String fromEmail;
    
    @Value("${giftwish.notifications.from-name:GiftWish}")
    private String fromName;
    
    /**
     * Send email with HTML content.
     * HTML कंटेंट के साथ ईमेल भेजें
     */
    @Async
    public void sendEmail(UUID logId, String to, String subject, String htmlContent) {
        NotificationLog notificationLog = logRepository.findById(logId).orElse(null);
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail, fromName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
            
            log.info("Email sent to: {}", to);
            
            // Update log
            if (notificationLog != null) {
                notificationLog.setStatus(NotificationStatus.SENT);
                notificationLog.setSentAt(LocalDateTime.now());
                logRepository.save(notificationLog);
            }
            
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            
            if (notificationLog != null) {
                notificationLog.setStatus(NotificationStatus.FAILED);
                notificationLog.setErrorMessage(e.getMessage());
                notificationLog.setRetryCount(notificationLog.getRetryCount() + 1);
                logRepository.save(notificationLog);
            }
        } catch (Exception e) {
            log.error("Unexpected error sending email: {}", e.getMessage());
            
            if (notificationLog != null) {
                notificationLog.setStatus(NotificationStatus.FAILED);
                notificationLog.setErrorMessage(e.getMessage());
                logRepository.save(notificationLog);
            }
        }
    }
    
    /**
     * Send email using Thymeleaf template.
     * Thymeleaf टेम्पलेट का उपयोग करके ईमेल भेजें
     */
    @Async
    public void sendTemplatedEmail(UUID logId, String to, String subject, 
                                   String templateName, Map<String, Object> variables) {
        try {
            Context context = new Context();
            context.setVariables(variables);
            
            String htmlContent = templateEngine.process(templateName, context);
            sendEmail(logId, to, subject, htmlContent);
            
        } catch (Exception e) {
            log.error("Failed to process email template {}: {}", templateName, e.getMessage());
            
            NotificationLog notificationLog = logRepository.findById(logId).orElse(null);
            if (notificationLog != null) {
                notificationLog.setStatus(NotificationStatus.FAILED);
                notificationLog.setErrorMessage("Template processing failed: " + e.getMessage());
                logRepository.save(notificationLog);
            }
        }
    }
    
    /**
     * Create a notification log entry.
     * नोटिफिकेशन लॉग प्रविष्टि बनाएं
     */
    public NotificationLog createLog(String to, String toName, String subject, 
                                      String body, String templateCode, 
                                      UUID eventId, String triggerType, UUID triggerId, String language) {
        NotificationLog log = NotificationLog.builder()
                .recipientEmail(to)
                .recipientName(toName)
                .subject(subject)
                .body(body)
                .templateCode(templateCode)
                .notificationType(NotificationType.EMAIL)
                .eventId(eventId)
                .triggerType(triggerType)
                .triggerId(triggerId)
                .language(language)
                .status(NotificationStatus.PENDING)
                .build();
        
        return logRepository.save(log);
    }
}
