package com.giftwish.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Kafka event for payment-related actions.
 * Published by payment-service, consumed by notification-service and analytics-service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEvent {
    
    private UUID eventId;
    private PaymentEventType eventType;
    
    // Payment Details
    private UUID orderId;
    private String razorpayPaymentId;
    private String razorpayOrderId;
    private BigDecimal amount;
    private String currency;
    private String paymentMethod;  // UPI, CARD, NETBANKING, WALLET
    
    // Entity being paid for
    private String entityType;     // FUND_CONTRIBUTION, GIFT_CONTRIBUTION
    private UUID entityId;         // fund_id or wishlist_item_id
    private String entityName;     // "Honeymoon Fund", "LED TV 55 inch"
    
    // Guest (who paid)
    private UUID guestId;
    private String guestName;
    private String guestEmail;
    private String guestPhone;
    private String guestMessage;   // Personal message with contribution
    private boolean isAnonymous;
    
    // Host (recipient)
    private UUID hostId;
    private UUID eventId2;         // Event UUID (renamed to avoid conflict)
    private String eventName;
    private String hostEmail;
    private String hostPhone;
    
    // Status
    private String status;         // SUCCESS, FAILED, PENDING
    private String failureReason;
    
    // Timestamps
    private LocalDateTime occurredAt;
    
    public enum PaymentEventType {
        PAYMENT_INITIATED,
        PAYMENT_SUCCESS,
        PAYMENT_FAILED,
        PAYMENT_REFUND_INITIATED,
        PAYMENT_REFUND_SUCCESS,
        PAYMENT_REFUND_FAILED,
        PAYOUT_INITIATED,
        PAYOUT_SUCCESS,
        PAYOUT_FAILED
    }
}
