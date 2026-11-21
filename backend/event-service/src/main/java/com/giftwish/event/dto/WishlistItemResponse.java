package com.giftwish.event.dto;

import com.giftwish.event.entity.WishlistItem;
import com.giftwish.event.entity.WishlistItem.ItemStatus;
import com.giftwish.event.entity.WishlistItem.ItemPriority;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for wishlist item details.
 * विशलिस्ट आइटम विवरण के लिए Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishlistItemResponse {
    
    private UUID id;
    private UUID eventId;
    
    // Item details
    private String name;
    private String nameHindi;
    private String description;
    private String descriptionHindi;
    private String category;
    private String brand;
    private String model;
    
    // Pricing
    private BigDecimal price;
    private String priceFormatted;
    private String currency;
    
    // Links
    private String purchaseUrl;
    private String storeName;
    private String imageUrl;
    
    // Quantity & Status
    private int quantityNeeded;
    private int quantityReserved;
    private int quantityPurchased;
    private int availableQuantity;
    private ItemStatus status;
    private String statusDisplay;
    private String statusDisplayHindi;
    
    // Group Gifting
    private boolean allowGroupGifting;
    private BigDecimal groupGiftingMinContribution;
    private BigDecimal groupGiftingCollected;
    private BigDecimal remainingAmount;
    private int fundingPercentage;
    
    // Priority
    private ItemPriority priority;
    private int displayOrder;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // ===== Factory Method =====
    
    public static WishlistItemResponse fromEntity(WishlistItem item) {
        return WishlistItemResponse.builder()
                .id(item.getId())
                .eventId(item.getEvent().getId())
                .name(item.getName())
                .nameHindi(item.getNameHindi())
                .description(item.getDescription())
                .descriptionHindi(item.getDescriptionHindi())
                .category(item.getCategory())
                .brand(item.getBrand())
                .model(item.getModel())
                .price(item.getPrice())
                .priceFormatted(formatPrice(item.getPrice()))
                .currency(item.getCurrency())
                .purchaseUrl(item.getPurchaseUrl())
                .storeName(item.getStoreName())
                .imageUrl(item.getImageUrl())
                .quantityNeeded(item.getQuantityNeeded())
                .quantityReserved(item.getQuantityReserved())
                .quantityPurchased(item.getQuantityPurchased())
                .availableQuantity(item.getAvailableQuantity())
                .status(item.getStatus())
                .statusDisplay(getStatusDisplay(item.getStatus()))
                .statusDisplayHindi(getStatusDisplayHindi(item.getStatus()))
                .allowGroupGifting(item.isAllowGroupGifting())
                .groupGiftingMinContribution(item.getGroupGiftingMinContribution())
                .groupGiftingCollected(item.getGroupGiftingCollected())
                .remainingAmount(item.getRemainingAmount())
                .fundingPercentage(item.getFundingPercentage())
                .priority(item.getPriority())
                .displayOrder(item.getDisplayOrder())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }
    
    private static String formatPrice(BigDecimal price) {
        if (price == null) return "₹0";
        return "₹" + String.format("%,.2f", price);
    }
    
    private static String getStatusDisplay(ItemStatus status) {
        return switch (status) {
            case AVAILABLE -> "Available";
            case PARTIALLY_FUNDED -> "Partially Funded";
            case RESERVED -> "Reserved";
            case PURCHASED -> "Purchased";
            case RECEIVED -> "Received";
            case UNAVAILABLE -> "Unavailable";
        };
    }
    
    private static String getStatusDisplayHindi(ItemStatus status) {
        return switch (status) {
            case AVAILABLE -> "उपलब्ध";
            case PARTIALLY_FUNDED -> "आंशिक रूप से फंडेड";
            case RESERVED -> "आरक्षित";
            case PURCHASED -> "खरीदा गया";
            case RECEIVED -> "प्राप्त हुआ";
            case UNAVAILABLE -> "अनुपलब्ध";
        };
    }
}
