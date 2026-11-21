package com.giftwish.gift.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * FundContribution entity - Records each contribution to a cash fund.
 * Tracks who contributed, how much, and the payment status.
 */
@Entity
@Table(name = "fund_contributions", indexes = {
    @Index(name = "idx_contribution_fund", columnList = "fund_id"),
    @Index(name = "idx_contribution_guest", columnList = "guest_id"),
    @Index(name = "idx_contribution_status", columnList = "payment_status"),
    @Index(name = "idx_contribution_date", columnList = "contributed_at")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundContribution {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // ===== Fund Reference =====
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fund_id", nullable = false)
    private CashFund fund;
    
    // ===== Guest Information =====
    
    @Column(name = "guest_id")
    private UUID guestId;  // User ID if logged in
    
    @Column(name = "guest_name", length = 100)
    private String guestName;
    
    @Column(name = "guest_email")
    private String guestEmail;
    
    @Column(name = "guest_phone", length = 15)
    private String guestPhone;
    
    // ===== Contribution Details =====
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
    
    @Column(length = 500)
    private String message;  // "Wishing you a wonderful honeymoon!"
    
    @Column(name = "message_hindi", length = 500)
    private String messageHindi;
    
    @Column(name = "is_anonymous")
    @Builder.Default
    private boolean isAnonymous = false;
    
    // ===== Payment Tracking =====
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    
    @Column(name = "payment_order_id")
    private UUID paymentOrderId;  // Reference to payment-service
    
    @Column(name = "razorpay_payment_id", length = 50)
    private String razorpayPaymentId;
    
    @Column(name = "payment_method", length = 30)
    private String paymentMethod;  // UPI, CARD, NETBANKING, WALLET
    
    // ===== Fees =====
    
    @Column(name = "platform_fee", precision = 10, scale = 2)
    private BigDecimal platformFee;
    
    @Column(name = "gateway_fee", precision = 10, scale = 2)
    private BigDecimal gatewayFee;
    
    @Column(name = "gst_amount", precision = 10, scale = 2)
    private BigDecimal gstAmount;
    
    @Column(name = "total_paid", precision = 10, scale = 2)
    private BigDecimal totalPaid;  // amount + fees
    
    // ===== Timestamps =====
    
    @CreationTimestamp
    @Column(name = "contributed_at", updatable = false)
    private LocalDateTime contributedAt;
    
    @Column(name = "payment_completed_at")
    private LocalDateTime paymentCompletedAt;
    
    // ===== Enums =====
    
    public enum PaymentStatus {
        PENDING,        // Payment initiated
        PROCESSING,     // Payment in progress
        COMPLETED,      // Payment successful
        FAILED,         // Payment failed
        REFUNDED,       // Full refund
        PARTIALLY_REFUNDED  // Partial refund
    }
    
    // ===== Helper Methods =====
    
    public String getDisplayName() {
        if (isAnonymous) {
            return "Anonymous / गुमनाम";
        }
        return guestName != null ? guestName : "Guest";
    }
}
