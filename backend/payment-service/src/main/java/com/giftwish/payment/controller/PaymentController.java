package com.giftwish.payment.controller;

import com.giftwish.common.dto.ApiResponse;
import com.giftwish.common.dto.PagedResponse;
import com.giftwish.payment.dto.*;
import com.giftwish.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for Payment operations.
 * भुगतान ऑपरेशन के लिए REST कंट्रोलर
 */
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {
    
    private final PaymentService paymentService;
    
    /**
     * Create a payment order.
     * POST /api/v1/payments/orders
     */
    @PostMapping("/orders")
    public ResponseEntity<ApiResponse<PaymentOrderResponse>> createOrder(
            @RequestHeader(value = "X-User-Id", required = false) UUID guestId,
            @Valid @RequestBody PaymentOrderRequest request) {
        
        PaymentOrderResponse order = paymentService.createOrder(guestId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(order,
                        "Payment order created. Please complete payment.",
                        "भुगतान ऑर्डर बनाया गया। कृपया भुगतान पूरा करें।"));
    }
    
    /**
     * Verify payment after completion.
     * POST /api/v1/payments/verify
     */
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<PaymentOrderResponse>> verifyPayment(
            @Valid @RequestBody PaymentVerificationRequest request) {
        
        PaymentOrderResponse order = paymentService.verifyPayment(request);
        return ResponseEntity.ok(ApiResponse.success(order,
                "Payment verified successfully! Thank you for your contribution.",
                "भुगतान सफलतापूर्वक सत्यापित! आपके योगदान के लिए धन्यवाद।"));
    }
    
    /**
     * Get order by ID.
     * GET /api/v1/payments/orders/{orderId}
     */
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<ApiResponse<PaymentOrderResponse>> getOrderById(
            @PathVariable UUID orderId) {
        
        PaymentOrderResponse order = paymentService.getOrderById(orderId);
        return ResponseEntity.ok(ApiResponse.success(order));
    }
    
    /**
     * Get order by Razorpay order ID.
     * GET /api/v1/payments/orders/razorpay/{razorpayOrderId}
     */
    @GetMapping("/orders/razorpay/{razorpayOrderId}")
    public ResponseEntity<ApiResponse<PaymentOrderResponse>> getOrderByRazorpayId(
            @PathVariable String razorpayOrderId) {
        
        PaymentOrderResponse order = paymentService.getOrderByRazorpayId(razorpayOrderId);
        return ResponseEntity.ok(ApiResponse.success(order));
    }
    
    /**
     * Get orders for an event.
     * GET /api/v1/payments/events/{eventId}/orders
     */
    @GetMapping("/events/{eventId}/orders")
    public ResponseEntity<ApiResponse<PagedResponse<PaymentOrderResponse>>> getEventOrders(
            @PathVariable UUID eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<PaymentOrderResponse> orders = paymentService.getOrdersByEventId(eventId, page, size);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }
    
    /**
     * Get my payments (guest's orders).
     * GET /api/v1/payments/my
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PagedResponse<PaymentOrderResponse>>> getMyOrders(
            @RequestHeader("X-User-Email") String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<PaymentOrderResponse> orders = paymentService.getOrdersByGuestEmail(email, page, size);
        return ResponseEntity.ok(ApiResponse.success(orders));
    }
    
    /**
     * Get Razorpay key ID (for frontend integration).
     * GET /api/v1/payments/config
     */
    @GetMapping("/config")
    public ResponseEntity<ApiResponse<PaymentConfig>> getPaymentConfig() {
        PaymentConfig config = PaymentConfig.builder()
                .razorpayKeyId(paymentService.getRazorpayKeyId())
                .currency("INR")
                .minAmount(100)
                .platformFeePercent(2.5)
                .gatewayFeePercent(2.0)
                .gstPercent(18.0)
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(config));
    }
    
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class PaymentConfig {
        private String razorpayKeyId;
        private String currency;
        private int minAmount;
        private double platformFeePercent;
        private double gatewayFeePercent;
        private double gstPercent;
    }
}
