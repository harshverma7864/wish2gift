package com.giftwish.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * PaymentTransaction entity - Records each payment attempt.
 * Multiple transactions can be associated with one order (retries).
 */
@Entity
@Table(name = "payment_transactions", indexes = {
    @Index(name = "idx_txn_order", columnList = "order_id"),
    @Index(name = "idx_txn_razorpay_payment", columnList = "razorpay_payment_id", unique = true),
    @Index(name = "idx_txn_status", columnList = "status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTransaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // ===== Order Reference =====
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private PaymentOrder order;
    
    // ===== Razorpay Details =====
    
    @Column(name = "razorpay_payment_id", unique = true, length = 50)
    private String razorpayPaymentId;  // pay_xyz123
    
    @Column(name = "razorpay_signature", length = 200)
    private String razorpaySignature;
    
    // ===== Payment Method Details =====
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 30)
    private PaymentMethod paymentMethod;
    
    // UPI Details
    @Column(name = "upi_vpa", length = 100)
    private String upiVpa;  // user@upi
    
    // Card Details (masked)
    @Column(name = "card_last4", length = 4)
    private String cardLast4;
    
    @Column(name = "card_network", length = 20)
    private String cardNetwork;  // visa, mastercard, rupay
    
    @Column(name = "card_type", length = 20)
    private String cardType;  // credit, debit
    
    @Column(name = "card_issuer", length = 100)
    private String cardIssuer;  // HDFC Bank
    
    // Bank Details
    @Column(name = "bank_name", length = 100)
    private String bankName;
    
    @Column(name = "bank_transaction_id", length = 100)
    private String bankTransactionId;
    
    // Wallet Details
    @Column(name = "wallet_name", length = 50)
    private String walletName;  // paytm, amazonpay
    
    // ===== Amount =====
    
    @Column(precision = 12, scale = 2)
    private BigDecimal amount;
    
    @Column(length = 3)
    @Builder.Default
    private String currency = "INR";
    
    // ===== Status =====
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TransactionStatus status = TransactionStatus.CREATED;
    
    @Column(name = "error_code", length = 50)
    private String errorCode;
    
    @Column(name = "error_description", length = 500)
    private String errorDescription;
    
    @Column(name = "error_source", length = 50)
    private String errorSource;  // bank, gateway, network
    
    @Column(name = "error_step", length = 50)
    private String errorStep;  // payment_authentication, payment_authorization
    
    @Column(name = "error_reason", length = 100)
    private String errorReason;  // insufficient_funds, card_declined
    
    // ===== Razorpay Webhook Data =====
    
    @Column(name = "webhook_received")
    @Builder.Default
    private boolean webhookReceived = false;
    
    @Column(name = "webhook_event", length = 50)
    private String webhookEvent;  // payment.captured, payment.failed
    
    @Column(name = "webhook_received_at")
    private LocalDateTime webhookReceivedAt;
    
    // ===== Timestamps =====
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    // ===== Enums =====
    
    public enum PaymentMethod {
        UPI,
        CARD,
        NETBANKING,
        WALLET,
        EMI,
        OTHER
    }
    
    public enum TransactionStatus {
        CREATED,        // Transaction initiated
        AUTHORIZED,     // Payment authorized (not yet captured)
        CAPTURED,       // Payment captured (successful)
        FAILED,         // Payment failed
        REFUNDED        // Payment refunded
    }
    
    // ===== Helper Methods =====
    
    public boolean isSuccessful() {
        return status == TransactionStatus.CAPTURED;
    }
    
    public String getPaymentMethodDisplay() {
        if (paymentMethod == null) return "Unknown";
        
        return switch (paymentMethod) {
            case UPI -> upiVpa != null ? "UPI (" + maskUpi(upiVpa) + ")" : "UPI";
            case CARD -> cardNetwork != null ? cardNetwork.toUpperCase() + " •••• " + cardLast4 : "Card";
            case NETBANKING -> bankName != null ? "Net Banking (" + bankName + ")" : "Net Banking";
            case WALLET -> walletName != null ? walletName : "Wallet";
            case EMI -> "EMI";
            default -> "Other";
        };
    }
    
    private String maskUpi(String vpa) {
        if (vpa == null || vpa.length() < 5) return "***";
        int atIndex = vpa.indexOf('@');
        if (atIndex <= 2) return vpa;
        return vpa.substring(0, 2) + "***" + vpa.substring(atIndex);
    }
}
