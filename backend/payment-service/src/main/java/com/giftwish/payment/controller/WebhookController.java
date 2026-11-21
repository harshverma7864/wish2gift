package com.giftwish.payment.controller;

import com.giftwish.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Razorpay Webhooks.
 * Razorpay वेबहुक के लिए REST कंट्रोलर
 * 
 * Razorpay sends webhooks for:
 * - payment.captured
 * - payment.failed
 * - refund.processed
 * - refund.failed
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
public class WebhookController {
    
    // TODO: Inject WebhookService when implemented
    
    /**
     * Razorpay webhook endpoint.
     * POST /api/v1/webhooks/razorpay
     */
    @PostMapping("/razorpay")
    public ResponseEntity<ApiResponse<String>> handleRazorpayWebhook(
            @RequestHeader("X-Razorpay-Signature") String signature,
            @RequestBody String payload) {
        
        log.info("Received Razorpay webhook");
        
        // TODO: Implement webhook processing:
        // 1. Verify signature
        // 2. Parse event type
        // 3. Process based on event type:
        //    - payment.captured -> Update order status, trigger notification
        //    - payment.failed -> Update order status, notify user
        //    - refund.processed -> Update refund status
        //    - refund.failed -> Update refund status, notify admin
        
        // For now, acknowledge receipt
        return ResponseEntity.ok(ApiResponse.success("Webhook received"));
    }
    
    /**
     * Health check for webhook endpoint.
     * GET /api/v1/webhooks/health
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("Webhook endpoint healthy"));
    }
}
