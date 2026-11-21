package com.giftwish.notification.controller;

import com.giftwish.common.dto.ApiResponse;
import com.giftwish.common.dto.PagedResponse;
import com.giftwish.notification.dto.NotificationResponse;
import com.giftwish.notification.dto.SendNotificationRequest;
import com.giftwish.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for Notification operations.
 * नोटिफिकेशन ऑपरेशन के लिए REST कंट्रोलर
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    
    /**
     * Send a notification (internal use).
     * POST /api/v1/notifications/send
     */
    @PostMapping("/send")
    public ResponseEntity<ApiResponse<NotificationResponse>> sendNotification(
            @Valid @RequestBody SendNotificationRequest request) {
        
        NotificationResponse response = notificationService.sendNotification(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response,
                        "Notification queued for delivery",
                        "नोटिफिकेशन डिलीवरी के लिए कतार में"));
    }
    
    /**
     * Get notifications for an event.
     * GET /api/v1/notifications/events/{eventId}
     */
    @GetMapping("/events/{eventId}")
    public ResponseEntity<ApiResponse<PagedResponse<NotificationResponse>>> getNotificationsByEvent(
            @PathVariable UUID eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<NotificationResponse> notifications = 
                notificationService.getNotificationsByEvent(eventId, page, size);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }
    
    /**
     * Get notifications for a recipient.
     * GET /api/v1/notifications/recipient
     */
    @GetMapping("/recipient")
    public ResponseEntity<ApiResponse<PagedResponse<NotificationResponse>>> getNotificationsByRecipient(
            @RequestParam String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<NotificationResponse> notifications = 
                notificationService.getNotificationsByRecipient(email, page, size);
        return ResponseEntity.ok(ApiResponse.success(notifications));
    }
    
    /**
     * Test send invitation email (for testing).
     * POST /api/v1/notifications/test/invitation
     */
    @PostMapping("/test/invitation")
    public ResponseEntity<ApiResponse<NotificationResponse>> testInvitation(
            @RequestParam UUID eventId,
            @RequestParam String email,
            @RequestParam(defaultValue = "Guest") String name,
            @RequestParam(defaultValue = "en") String language) {
        
        NotificationResponse response = notificationService.sendEventInvitation(
                eventId,
                email,
                name,
                "Test Event - Rahul & Priya Wedding",
                "January 15, 2027",
                "Rahul & Priya",
                "TEST1234",
                language
        );
        
        return ResponseEntity.ok(ApiResponse.success(response,
                "Test invitation sent",
                "टेस्ट निमंत्रण भेजा गया"));
    }
    
    /**
     * Health check.
     * GET /api/v1/notifications/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Notification service is healthy"));
    }
}
