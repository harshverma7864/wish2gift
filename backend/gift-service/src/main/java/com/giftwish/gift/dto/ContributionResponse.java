package com.giftwish.gift.dto;

import com.giftwish.gift.entity.FundContribution;
import com.giftwish.gift.entity.FundContribution.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for contribution details.
 * योगदान विवरण के लिए Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContributionResponse {
    
    private UUID id;
    private UUID fundId;
    private String fundName;
    
    // Guest info
    private UUID guestId;
    private String guestName;
    private String displayName;  // Handles anonymous
    private String guestEmail;
    private String guestPhone;
    
    // Contribution details
    private BigDecimal amount;
    private String amountFormatted;
    private String message;
    private String messageHindi;
    private boolean isAnonymous;
    
    // Payment
    private PaymentStatus paymentStatus;
    private String paymentStatusDisplay;
    private String paymentStatusDisplayHindi;
    private UUID paymentOrderId;
    private String paymentMethod;
    
    // Fees (shown to guest before payment)
    private BigDecimal platformFee;
    private BigDecimal gatewayFee;
    private BigDecimal gstAmount;
    private BigDecimal totalPaid;
    private String totalPaidFormatted;
    
    // Timestamps
    private LocalDateTime contributedAt;
    private LocalDateTime paymentCompletedAt;
    
    // ===== Factory Method =====
    
    public static ContributionResponse fromEntity(FundContribution contribution) {
        return ContributionResponse.builder()
                .id(contribution.getId())
                .fundId(contribution.getFund().getId())
                .fundName(contribution.getFund().getName())
                .guestId(contribution.getGuestId())
                .guestName(contribution.getGuestName())
                .displayName(contribution.getDisplayName())
                .guestEmail(contribution.getGuestEmail())
                .guestPhone(contribution.getGuestPhone())
                .amount(contribution.getAmount())
                .amountFormatted(formatAmount(contribution.getAmount()))
                .message(contribution.getMessage())
                .messageHindi(contribution.getMessageHindi())
                .isAnonymous(contribution.isAnonymous())
                .paymentStatus(contribution.getPaymentStatus())
                .paymentStatusDisplay(getPaymentStatusDisplay(contribution.getPaymentStatus()))
                .paymentStatusDisplayHindi(getPaymentStatusDisplayHindi(contribution.getPaymentStatus()))
                .paymentOrderId(contribution.getPaymentOrderId())
                .paymentMethod(contribution.getPaymentMethod())
                .platformFee(contribution.getPlatformFee())
                .gatewayFee(contribution.getGatewayFee())
                .gstAmount(contribution.getGstAmount())
                .totalPaid(contribution.getTotalPaid())
                .totalPaidFormatted(formatAmount(contribution.getTotalPaid()))
                .contributedAt(contribution.getContributedAt())
                .paymentCompletedAt(contribution.getPaymentCompletedAt())
                .build();
    }
    
    private static String formatAmount(BigDecimal amount) {
        if (amount == null) return "₹0";
        return "₹" + String.format("%,.2f", amount);
    }
    
    private static String getPaymentStatusDisplay(PaymentStatus status) {
        return switch (status) {
            case PENDING -> "Pending";
            case PROCESSING -> "Processing";
            case COMPLETED -> "Completed";
            case FAILED -> "Failed";
            case REFUNDED -> "Refunded";
            case PARTIALLY_REFUNDED -> "Partially Refunded";
        };
    }
    
    private static String getPaymentStatusDisplayHindi(PaymentStatus status) {
        return switch (status) {
            case PENDING -> "लंबित";
            case PROCESSING -> "प्रोसेसिंग";
            case COMPLETED -> "पूर्ण";
            case FAILED -> "विफल";
            case REFUNDED -> "वापस किया गया";
            case PARTIALLY_REFUNDED -> "आंशिक वापसी";
        };
    }
}
