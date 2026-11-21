package com.giftwish.payment.dto;

import com.giftwish.payment.entity.PaymentOrder;
import com.giftwish.payment.entity.PaymentOrder.EntityType;
import com.giftwish.payment.entity.PaymentOrder.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for payment order details.
 * भुगतान ऑर्डर विवरण के लिए Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrderResponse {
    
    private UUID id;
    private String razorpayOrderId;
    private String razorpayReceipt;
    
    // What's being paid for
    private EntityType entityType;
    private UUID entityId;
    private String entityName;
    private UUID eventId;
    
    // Amounts
    private BigDecimal baseAmount;
    private String baseAmountFormatted;
    private BigDecimal platformFee;
    private BigDecimal gatewayFee;
    private BigDecimal gstAmount;
    private BigDecimal totalAmount;
    private String totalAmountFormatted;
    private Long amountInPaise;
    private String currency;
    
    // Guest info
    private UUID guestId;
    private String guestName;
    private String guestEmail;
    private String guestPhone;
    
    // Status
    private OrderStatus status;
    private String statusDisplay;
    private String statusDisplayHindi;
    
    // Message
    private String message;
    private boolean isAnonymous;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private LocalDateTime paidAt;
    
    // ===== Factory Method =====
    
    public static PaymentOrderResponse fromEntity(PaymentOrder order) {
        return PaymentOrderResponse.builder()
                .id(order.getId())
                .razorpayOrderId(order.getRazorpayOrderId())
                .razorpayReceipt(order.getRazorpayReceipt())
                .entityType(order.getEntityType())
                .entityId(order.getEntityId())
                .entityName(order.getEntityName())
                .eventId(order.getEventId())
                .baseAmount(order.getBaseAmount())
                .baseAmountFormatted(formatAmount(order.getBaseAmount()))
                .platformFee(order.getPlatformFee())
                .gatewayFee(order.getGatewayFee())
                .gstAmount(order.getGstAmount())
                .totalAmount(order.getTotalAmount())
                .totalAmountFormatted(formatAmount(order.getTotalAmount()))
                .amountInPaise(order.getAmountInPaise())
                .currency(order.getCurrency())
                .guestId(order.getGuestId())
                .guestName(order.getGuestName())
                .guestEmail(order.getGuestEmail())
                .guestPhone(order.getGuestPhone())
                .status(order.getStatus())
                .statusDisplay(getStatusDisplay(order.getStatus()))
                .statusDisplayHindi(getStatusDisplayHindi(order.getStatus()))
                .message(order.getMessage())
                .isAnonymous(order.isAnonymous())
                .createdAt(order.getCreatedAt())
                .expiresAt(order.getExpiresAt())
                .paidAt(order.getPaidAt())
                .build();
    }
    
    private static String formatAmount(BigDecimal amount) {
        if (amount == null) return "₹0";
        return "₹" + String.format("%,.2f", amount);
    }
    
    private static String getStatusDisplay(OrderStatus status) {
        return switch (status) {
            case CREATED -> "Payment Initiated";
            case PENDING -> "Payment Pending";
            case PAID -> "Payment Successful";
            case FAILED -> "Payment Failed";
            case EXPIRED -> "Payment Expired";
            case REFUND_PENDING -> "Refund Processing";
            case REFUNDED -> "Refunded";
        };
    }
    
    private static String getStatusDisplayHindi(OrderStatus status) {
        return switch (status) {
            case CREATED -> "भुगतान शुरू किया गया";
            case PENDING -> "भुगतान लंबित";
            case PAID -> "भुगतान सफल";
            case FAILED -> "भुगतान विफल";
            case EXPIRED -> "भुगतान समाप्त";
            case REFUND_PENDING -> "रिफंड प्रोसेसिंग";
            case REFUNDED -> "वापस किया गया";
        };
    }
}
