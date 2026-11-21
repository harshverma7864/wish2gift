package com.giftwish.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Refund entity - Tracks refund requests and their status.
 */
@Entity
@Table(name = "refunds", indexes = {
    @Index(name = "idx_refund_txn", columnList = "transaction_id"),
    @Index(name = "idx_refund_razorpay", columnList = "razorpay_refund_id", unique = true),
    @Index(name = "idx_refund_status", columnList = "status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Refund {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // ===== Transaction Reference =====
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    private PaymentTransaction transaction;
    
    // ===== Razorpay Details =====
    
    @Column(name = "razorpay_refund_id", unique = true, length = 50)
    private String razorpayRefundId;  // rfnd_xyz123
    
    @Column(name = "razorpay_payment_id", length = 50)
    private String razorpayPaymentId;
    
    // ===== Amount =====
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
    
    @Column(length = 3)
    @Builder.Default
    private String currency = "INR";
    
    // ===== Reason =====
    
    @Enumerated(EnumType.STRING)
    @Column(name = "refund_reason", length = 50)
    private RefundReason refundReason;
    
    @Column(name = "reason_description", length = 500)
    private String reasonDescription;
    
    @Column(length = 1000)
    private String notes;
    
    // ===== Status =====
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RefundStatus status = RefundStatus.PENDING;
    
    @Column(name = "failure_reason", length = 200)
    private String failureReason;
    
    // ===== Initiated By =====
    
    @Column(name = "initiated_by")
    private UUID initiatedBy;  // User ID (admin or host)
    
    @Enumerated(EnumType.STRING)
    @Column(name = "initiated_by_type", length = 20)
    private InitiatorType initiatedByType;
    
    // ===== Speed =====
    
    @Enumerated(EnumType.STRING)
    @Column(name = "speed", length = 20)
    @Builder.Default
    private RefundSpeed speed = RefundSpeed.NORMAL;
    
    // ===== Timestamps =====
    
    @CreationTimestamp
    @Column(name = "initiated_at", updatable = false)
    private LocalDateTime initiatedAt;
    
    @Column(name = "processed_at")
    private LocalDateTime processedAt;
    
    // ===== Enums =====
    
    public enum RefundReason {
        DUPLICATE_PAYMENT,      // Guest paid twice
        EVENT_CANCELLED,        // Event was cancelled
        GUEST_REQUEST,          // Guest requested refund
        HOST_REQUEST,           // Host initiated refund
        FRAUDULENT,             // Fraudulent transaction
        TECHNICAL_ERROR,        // Payment system error
        OTHER
    }
    
    public enum RefundStatus {
        PENDING,        // Refund requested
        PROCESSING,     // Being processed by Razorpay
        PROCESSED,      // Successfully refunded
        FAILED          // Refund failed
    }
    
    public enum InitiatorType {
        SYSTEM,         // Automatic refund
        HOST,           // Event host
        GUEST,          // Guest request
        ADMIN           // Platform admin
    }
    
    public enum RefundSpeed {
        NORMAL,     // 5-7 business days
        OPTIMUM     // Instant to source (higher fee)
    }
}
