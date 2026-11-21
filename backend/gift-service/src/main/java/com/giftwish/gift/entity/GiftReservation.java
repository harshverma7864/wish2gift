package com.giftwish.gift.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * GiftReservation entity - Tracks when a guest reserves a wishlist item.
 * Can be for full item or group gifting contribution.
 */
@Entity
@Table(name = "gift_reservations", indexes = {
    @Index(name = "idx_reservation_item", columnList = "wishlist_item_id"),
    @Index(name = "idx_reservation_guest", columnList = "guest_id"),
    @Index(name = "idx_reservation_event", columnList = "event_id"),
    @Index(name = "idx_reservation_status", columnList = "status")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GiftReservation {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // ===== References =====
    
    @Column(name = "wishlist_item_id", nullable = false)
    private UUID wishlistItemId;
    
    @Column(name = "event_id", nullable = false)
    private UUID eventId;
    
    // ===== Guest Information =====
    
    @Column(name = "guest_id")
    private UUID guestId;
    
    @Column(name = "guest_name", length = 100)
    private String guestName;
    
    @Column(name = "guest_email")
    private String guestEmail;
    
    @Column(name = "guest_phone", length = 15)
    private String guestPhone;
    
    // ===== Reservation Details =====
    
    @Enumerated(EnumType.STRING)
    @Column(name = "reservation_type", nullable = false, length = 20)
    private ReservationType reservationType;
    
    @Column(name = "quantity")
    @Builder.Default
    private int quantity = 1;  // For full reservations
    
    @Column(name = "contribution_amount", precision = 10, scale = 2)
    private BigDecimal contributionAmount;  // For group gifting
    
    @Column(length = 500)
    private String message;
    
    @Column(name = "is_anonymous")
    @Builder.Default
    private boolean isAnonymous = false;
    
    // ===== Status =====
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ReservationStatus status = ReservationStatus.RESERVED;
    
    // ===== Payment (for group gifting) =====
    
    @Column(name = "payment_order_id")
    private UUID paymentOrderId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", length = 20)
    private PaymentStatus paymentStatus;
    
    // ===== Fulfillment =====
    
    @Column(name = "purchased_at")
    private LocalDateTime purchasedAt;
    
    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
    
    @Column(name = "tracking_number", length = 100)
    private String trackingNumber;
    
    // ===== Timestamps =====
    
    @CreationTimestamp
    @Column(name = "reserved_at", updatable = false)
    private LocalDateTime reservedAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;  // Auto-release if not purchased
    
    // ===== Enums =====
    
    public enum ReservationType {
        FULL,           // Reserved entire item
        GROUP_GIFTING   // Contributing to group purchase
    }
    
    public enum ReservationStatus {
        RESERVED,       // Item reserved, not yet purchased
        PURCHASED,      // Guest purchased the item
        DELIVERED,      // Item delivered to host
        CANCELLED,      // Reservation cancelled
        EXPIRED         // Auto-expired after timeout
    }
    
    public enum PaymentStatus {
        PENDING,
        COMPLETED,
        FAILED,
        REFUNDED
    }
}
