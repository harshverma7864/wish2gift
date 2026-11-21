package com.giftwish.event.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * WishlistItem entity - Physical gift items that guests can reserve.
 * Example: LED TV, Microwave, Dinner Set, etc.
 */
@Entity
@Table(name = "wishlist_items", indexes = {
    @Index(name = "idx_wishlist_event", columnList = "event_id"),
    @Index(name = "idx_wishlist_status", columnList = "status"),
    @Index(name = "idx_wishlist_category", columnList = "category")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishlistItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // ===== Event Reference =====
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;
    
    // ===== Item Details =====
    
    @Column(nullable = false, length = 200)
    private String name;  // "Samsung 55\" LED TV"
    
    @Column(name = "name_hindi", length = 200)
    private String nameHindi;  // "सैमसंग 55\" LED टीवी"
    
    @Column(length = 1000)
    private String description;
    
    @Column(name = "description_hindi", length = 1000)
    private String descriptionHindi;
    
    @Column(length = 50)
    private String category;  // "Electronics", "Kitchen", "Home Decor"
    
    @Column(length = 100)
    private String brand;
    
    @Column(length = 100)
    private String model;
    
    // ===== Pricing =====
    
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;
    
    @Column(length = 3)
    @Builder.Default
    private String currency = "INR";
    
    // ===== Purchase Links =====
    
    @Column(name = "purchase_url", length = 1000)
    private String purchaseUrl;  // Amazon/Flipkart link
    
    @Column(name = "store_name", length = 100)
    private String storeName;  // "Amazon", "Flipkart", "Local Store"
    
    // ===== Media =====
    
    @Column(name = "image_url", length = 500)
    private String imageUrl;
    
    // ===== Quantity & Status =====
    
    @Column(name = "quantity_needed")
    @Builder.Default
    private int quantityNeeded = 1;
    
    @Column(name = "quantity_reserved")
    @Builder.Default
    private int quantityReserved = 0;
    
    @Column(name = "quantity_purchased")
    @Builder.Default
    private int quantityPurchased = 0;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ItemStatus status = ItemStatus.AVAILABLE;
    
    // ===== Group Gifting =====
    
    @Column(name = "allow_group_gifting")
    @Builder.Default
    private boolean allowGroupGifting = true;
    
    @Column(name = "group_gifting_min", precision = 10, scale = 2)
    private BigDecimal groupGiftingMinContribution;  // Min contribution for group gifting
    
    @Column(name = "group_gifting_collected", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal groupGiftingCollected = BigDecimal.ZERO;
    
    // ===== Priority =====
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private ItemPriority priority = ItemPriority.NORMAL;
    
    @Column(name = "display_order")
    @Builder.Default
    private int displayOrder = 0;
    
    // ===== Timestamps =====
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ===== Enums =====
    
    public enum ItemStatus {
        AVAILABLE,      // Can be reserved
        PARTIALLY_FUNDED,  // Group gifting in progress
        RESERVED,       // Fully reserved by guest(s)
        PURCHASED,      // Guest marked as purchased
        RECEIVED,       // Host confirmed receipt
        UNAVAILABLE     // Removed from wishlist
    }
    
    public enum ItemPriority {
        HIGH,       // Most wanted
        NORMAL,     // Standard
        LOW         // Nice to have
    }
    
    // ===== Helper Methods =====
    
    public boolean isFullyReserved() {
        return quantityReserved >= quantityNeeded;
    }
    
    public boolean isFullyFunded() {
        if (!allowGroupGifting) return false;
        return groupGiftingCollected.compareTo(price) >= 0;
    }
    
    public int getAvailableQuantity() {
        return quantityNeeded - quantityReserved;
    }
    
    public BigDecimal getRemainingAmount() {
        if (!allowGroupGifting) return price;
        return price.subtract(groupGiftingCollected);
    }
    
    public int getFundingPercentage() {
        if (!allowGroupGifting || price.compareTo(BigDecimal.ZERO) == 0) return 0;
        return groupGiftingCollected.multiply(BigDecimal.valueOf(100))
                .divide(price, 0, java.math.RoundingMode.FLOOR)
                .intValue();
    }
}
