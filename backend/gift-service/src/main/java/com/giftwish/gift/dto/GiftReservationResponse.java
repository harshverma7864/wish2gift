package com.giftwish.gift.dto;

import com.giftwish.gift.entity.GiftReservation;
import com.giftwish.gift.entity.GiftReservation.ReservationType;
import com.giftwish.gift.entity.GiftReservation.ReservationStatus;
import com.giftwish.gift.entity.GiftReservation.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for gift reservation details.
 * गिफ्ट आरक्षण विवरण के लिए Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GiftReservationResponse {
    
    private UUID id;
    private UUID wishlistItemId;
    private UUID eventId;
    
    // Guest info
    private UUID guestId;
    private String guestName;
    private String guestEmail;
    private String guestPhone;
    
    // Reservation details
    private ReservationType reservationType;
    private String reservationTypeDisplay;
    private int quantity;
    private BigDecimal contributionAmount;
    private String contributionAmountFormatted;
    private String message;
    private boolean isAnonymous;
    
    // Status
    private ReservationStatus status;
    private String statusDisplay;
    private String statusDisplayHindi;
    
    // Payment
    private UUID paymentOrderId;
    private PaymentStatus paymentStatus;
    
    // Fulfillment
    private LocalDateTime purchasedAt;
    private LocalDateTime deliveredAt;
    private String trackingNumber;
    
    // Timestamps
    private LocalDateTime reservedAt;
    private LocalDateTime expiresAt;
    
    // ===== Factory Method =====
    
    public static GiftReservationResponse fromEntity(GiftReservation reservation) {
        return GiftReservationResponse.builder()
                .id(reservation.getId())
                .wishlistItemId(reservation.getWishlistItemId())
                .eventId(reservation.getEventId())
                .guestId(reservation.getGuestId())
                .guestName(reservation.getGuestName())
                .guestEmail(reservation.getGuestEmail())
                .guestPhone(reservation.getGuestPhone())
                .reservationType(reservation.getReservationType())
                .reservationTypeDisplay(getReservationTypeDisplay(reservation.getReservationType()))
                .quantity(reservation.getQuantity())
                .contributionAmount(reservation.getContributionAmount())
                .contributionAmountFormatted(formatAmount(reservation.getContributionAmount()))
                .message(reservation.getMessage())
                .isAnonymous(reservation.isAnonymous())
                .status(reservation.getStatus())
                .statusDisplay(getStatusDisplay(reservation.getStatus()))
                .statusDisplayHindi(getStatusDisplayHindi(reservation.getStatus()))
                .paymentOrderId(reservation.getPaymentOrderId())
                .paymentStatus(reservation.getPaymentStatus())
                .purchasedAt(reservation.getPurchasedAt())
                .deliveredAt(reservation.getDeliveredAt())
                .trackingNumber(reservation.getTrackingNumber())
                .reservedAt(reservation.getReservedAt())
                .expiresAt(reservation.getExpiresAt())
                .build();
    }
    
    private static String formatAmount(BigDecimal amount) {
        if (amount == null) return null;
        return "₹" + String.format("%,.2f", amount);
    }
    
    private static String getReservationTypeDisplay(ReservationType type) {
        return switch (type) {
            case FULL -> "Full Reservation";
            case GROUP_GIFTING -> "Group Gifting Contribution";
        };
    }
    
    private static String getStatusDisplay(ReservationStatus status) {
        return switch (status) {
            case RESERVED -> "Reserved";
            case PURCHASED -> "Purchased";
            case DELIVERED -> "Delivered";
            case CANCELLED -> "Cancelled";
            case EXPIRED -> "Expired";
        };
    }
    
    private static String getStatusDisplayHindi(ReservationStatus status) {
        return switch (status) {
            case RESERVED -> "आरक्षित";
            case PURCHASED -> "खरीदा गया";
            case DELIVERED -> "डिलीवर हो गया";
            case CANCELLED -> "रद्द";
            case EXPIRED -> "समाप्त";
        };
    }
}
