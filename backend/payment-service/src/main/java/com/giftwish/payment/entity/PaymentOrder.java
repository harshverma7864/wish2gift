package com.giftwish.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * PaymentOrder entity - Created before initiating payment with Razorpay.
 * Stores all payment details and tracks the payment lifecycle.
 */
@Entity
@Table(name = "payment_orders", indexes = {
    @Index(name = "idx_order_razorpay", columnList = "razorpay_order_id", unique = true),
    @Index(name = "idx_order_entity", columnList = "entity_type, entity_id"),
    @Index(name = "idx_order_guest", columnList = "guest_id"),
    @Index(name = "idx_order_status", columnList = "status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrder {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // ===== Razorpay Details =====
    
    @Column(name = "razorpay_order_id", unique = true, length = 50)
    private String razorpayOrderId;  // order_xyz123
    
    @Column(name = "razorpay_receipt", length = 100)
    private String razorpayReceipt;  // Our internal reference
    
    // ===== What is being paid for =====
    
    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false, length = 30)
    private EntityType entityType;
    
    @Column(name = "entity_id", nullable = false)
    private UUID entityId;  // fund_id or wishlist_item_id
    
    @Column(name = "entity_name", length = 200)
    private String entityName;  // "Honeymoon Fund" for display
    
    @Column(name = "event_id")
    private UUID eventId;
    
    // ===== Amounts =====
    
    @Column(name = "base_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseAmount;  // Contribution amount
    
    @Column(name = "platform_fee", precision = 10, scale = 2)
    private BigDecimal platformFee;
    
    @Column(name = "gateway_fee", precision = 10, scale = 2)
    private BigDecimal gatewayFee;
    
    @Column(name = "gst_amount", precision = 10, scale = 2)
    private BigDecimal gstAmount;
    
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;  // Final amount charged
    
    @Column(name = "amount_in_paise")
    private Long amountInPaise;  // Razorpay uses paise
    
    @Column(length = 3)
    @Builder.Default
    private String currency = "INR";
    
    // ===== Guest Information =====
    
    @Column(name = "guest_id")
    private UUID guestId;
    
    @Column(name = "guest_email")
    private String guestEmail;
    
    @Column(name = "guest_phone", length = 15)
    private String guestPhone;
    
    @Column(name = "guest_name", length = 100)
    private String guestName;
    
    // ===== Host Information =====
    
    @Column(name = "host_id")
    private UUID hostId;
    
    // ===== Status =====
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.CREATED;
    
    // ===== Metadata =====
    
    @Column(length = 500)
    private String message;  // Gift message from guest
    
    @Column(name = "is_anonymous")
    @Builder.Default
    private boolean isAnonymous = false;
    
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    
    @Column(name = "user_agent", length = 500)
    private String userAgent;
    
    // ===== Idempotency =====
    
    @Column(name = "idempotency_key", unique = true, length = 100)
    private String idempotencyKey;  // Prevent duplicate payments
    
    // ===== Timestamps =====
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;  // Order expiry (30 mins)
    
    @Column(name = "paid_at")
    private LocalDateTime paidAt;
    
    // ===== Enums =====
    
    public enum EntityType {
        FUND_CONTRIBUTION,      // Contributing to cash fund
        GIFT_CONTRIBUTION,      // Group gifting for wishlist item
        FULL_GIFT_PURCHASE      // Full item (future: if we add marketplace)
    }
    
    public enum OrderStatus {
        CREATED,        // Order created, payment not initiated
        PENDING,        // Payment initiated, waiting for completion
        PAID,           // Payment successful
        FAILED,         // Payment failed
        EXPIRED,        // Order expired (timeout)
        REFUND_PENDING, // Refund initiated
        REFUNDED        // Fully refunded
    }
    
    // ===== Helper Methods =====
    
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean canBeProcessed() {
        return status == OrderStatus.CREATED && !isExpired();
    }
    
    @PrePersist
    public void prePersist() {
        if (amountInPaise == null && totalAmount != null) {
            amountInPaise = totalAmount.multiply(BigDecimal.valueOf(100)).longValue();
        }
        if (expiresAt == null) {
            expiresAt = LocalDateTime.now().plusMinutes(30);
        }
    }
}
