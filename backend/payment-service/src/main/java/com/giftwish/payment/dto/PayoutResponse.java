package com.giftwish.payment.dto;

import com.giftwish.payment.entity.Payout;
import com.giftwish.payment.entity.Payout.PayoutStatus;
import com.giftwish.payment.entity.Payout.PayoutMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for payout details.
 * पेआउट विवरण के लिए Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayoutResponse {
    
    private UUID id;
    private UUID eventId;
    private UUID hostId;
    private UUID fundId;
    
    // Bank details (masked)
    private String bankAccountNumberMasked;
    private String bankIfsc;
    private String bankName;
    private String accountHolderName;
    private String upiVpa;
    
    // Amounts
    private BigDecimal totalContributions;
    private String totalContributionsFormatted;
    private BigDecimal platformFees;
    private BigDecimal gatewayFees;
    private BigDecimal gstAmount;
    private BigDecimal payoutAmount;
    private String payoutAmountFormatted;
    private String currency;
    
    // Razorpay details
    private String razorpayPayoutId;
    private String utrNumber;
    
    // Status
    private PayoutStatus status;
    private String statusDisplay;
    private String statusDisplayHindi;
    private String failureReason;
    
    // Mode
    private PayoutMode mode;
    private String modeDisplay;
    
    // Timestamps
    private LocalDateTime requestedAt;
    private LocalDateTime processedAt;
    private LocalDateTime completedAt;
    
    // ===== Factory Method =====
    
    public static PayoutResponse fromEntity(Payout payout) {
        return PayoutResponse.builder()
                .id(payout.getId())
                .eventId(payout.getEventId())
                .hostId(payout.getHostId())
                .fundId(payout.getFundId())
                .bankAccountNumberMasked(maskAccountNumber(payout.getBankAccountNumber()))
                .bankIfsc(payout.getBankIfsc())
                .bankName(payout.getBankName())
                .accountHolderName(payout.getAccountHolderName())
                .upiVpa(payout.getUpiVpa())
                .totalContributions(payout.getTotalContributions())
                .totalContributionsFormatted(formatAmount(payout.getTotalContributions()))
                .platformFees(payout.getPlatformFees())
                .gatewayFees(payout.getGatewayFees())
                .gstAmount(payout.getGstAmount())
                .payoutAmount(payout.getPayoutAmount())
                .payoutAmountFormatted(formatAmount(payout.getPayoutAmount()))
                .currency(payout.getCurrency())
                .razorpayPayoutId(payout.getRazorpayPayoutId())
                .utrNumber(payout.getUtrNumber())
                .status(payout.getStatus())
                .statusDisplay(getStatusDisplay(payout.getStatus()))
                .statusDisplayHindi(getStatusDisplayHindi(payout.getStatus()))
                .failureReason(payout.getFailureReason())
                .mode(payout.getMode())
                .modeDisplay(getModeDisplay(payout.getMode()))
                .requestedAt(payout.getRequestedAt())
                .processedAt(payout.getProcessedAt())
                .completedAt(payout.getCompletedAt())
                .build();
    }
    
    private static String maskAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() < 4) return "****";
        return "****" + accountNumber.substring(accountNumber.length() - 4);
    }
    
    private static String formatAmount(BigDecimal amount) {
        if (amount == null) return "₹0";
        return "₹" + String.format("%,.2f", amount);
    }
    
    private static String getStatusDisplay(PayoutStatus status) {
        return switch (status) {
            case REQUESTED -> "Payout Requested";
            case PENDING -> "Under Review";
            case PROCESSING -> "Processing";
            case COMPLETED -> "Completed";
            case FAILED -> "Failed";
            case REVERSED -> "Reversed";
        };
    }
    
    private static String getStatusDisplayHindi(PayoutStatus status) {
        return switch (status) {
            case REQUESTED -> "पेआउट अनुरोधित";
            case PENDING -> "समीक्षा में";
            case PROCESSING -> "प्रोसेसिंग";
            case COMPLETED -> "पूर्ण";
            case FAILED -> "विफल";
            case REVERSED -> "वापस किया गया";
        };
    }
    
    private static String getModeDisplay(PayoutMode mode) {
        return switch (mode) {
            case NEFT -> "NEFT (2-3 hours)";
            case RTGS -> "RTGS (Instant for large amounts)";
            case IMPS -> "IMPS (Instant)";
            case UPI -> "UPI (Instant)";
        };
    }
}
