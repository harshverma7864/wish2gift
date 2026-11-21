package com.giftwish.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Payout entity - Tracks payouts to hosts (couples).
 * When hosts withdraw their collected funds.
 */
@Entity
@Table(name = "payouts", indexes = {
    @Index(name = "idx_payout_event", columnList = "event_id"),
    @Index(name = "idx_payout_host", columnList = "host_id"),
    @Index(name = "idx_payout_status", columnList = "status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payout {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // ===== Event & Host =====
    
    @Column(name = "event_id", nullable = false)
    private UUID eventId;
    
    @Column(name = "host_id", nullable = false)
    private UUID hostId;
    
    @Column(name = "fund_id")
    private UUID fundId;  // If specific to one fund
    
    // ===== Bank Details (Encrypted in production) =====
    
    @Column(name = "bank_account_number", length = 50)
    private String bankAccountNumber;  // Should be encrypted
    
    @Column(name = "bank_ifsc", length = 20)
    private String bankIfsc;
    
    @Column(name = "bank_name", length = 100)
    private String bankName;
    
    @Column(name = "account_holder_name", length = 100)
    private String accountHolderName;
    
    @Column(name = "account_type", length = 20)
    private String accountType;  // savings, current
    
    // ===== UPI (Alternative) =====
    
    @Column(name = "upi_vpa", length = 100)
    private String upiVpa;
    
    // ===== Amounts =====
    
    @Column(name = "total_contributions", precision = 12, scale = 2)
    private BigDecimal totalContributions;  // Total collected
    
    @Column(name = "platform_fees", precision = 10, scale = 2)
    private BigDecimal platformFees;  // Our fee
    
    @Column(name = "gateway_fees", precision = 10, scale = 2)
    private BigDecimal gatewayFees;  // Razorpay's fee
    
    @Column(name = "gst_amount", precision = 10, scale = 2)
    private BigDecimal gstAmount;
    
    @Column(name = "payout_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal payoutAmount;  // Final amount to transfer
    
    @Column(length = 3)
    @Builder.Default
    private String currency = "INR";
    
    // ===== Razorpay Details =====
    
    @Column(name = "razorpay_payout_id", length = 50)
    private String razorpayPayoutId;
    
    @Column(name = "razorpay_fund_account_id", length = 50)
    private String razorpayFundAccountId;
    
    @Column(name = "utr_number", length = 50)
    private String utrNumber;  // Bank transfer reference
    
    // ===== Status =====
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PayoutStatus status = PayoutStatus.REQUESTED;
    
    @Column(name = "failure_reason", length = 500)
    private String failureReason;
    
    // ===== Mode =====
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private PayoutMode mode = PayoutMode.NEFT;
    
    // ===== Timestamps =====
    
    @CreationTimestamp
    @Column(name = "requested_at", updatable = false)
    private LocalDateTime requestedAt;
    
    @Column(name = "processed_at")
    private LocalDateTime processedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    // ===== Enums =====
    
    public enum PayoutStatus {
        REQUESTED,      // Host requested payout
        PENDING,        // Under review
        PROCESSING,     // Being processed
        COMPLETED,      // Successfully transferred
        FAILED,         // Transfer failed
        REVERSED        // Reversed after completion
    }
    
    public enum PayoutMode {
        NEFT,       // 2-3 hours
        RTGS,       // Instant for large amounts
        IMPS,       // Instant
        UPI         // Instant
    }
}
