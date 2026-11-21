package com.giftwish.event.dto;

import com.giftwish.event.entity.WishlistItem.ItemPriority;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for creating/updating wishlist items.
 * विशलिस्ट आइटम बनाने/अपडेट करने के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishlistItemRequest {
    
    @NotBlank(message = "Item name is required / आइटम का नाम आवश्यक है")
    @Size(max = 200)
    private String name;
    
    @Size(max = 200)
    private String nameHindi;
    
    @Size(max = 1000)
    private String description;
    
    @Size(max = 1000)
    private String descriptionHindi;
    
    @Size(max = 50)
    private String category;
    
    @Size(max = 100)
    private String brand;
    
    @Size(max = 100)
    private String model;
    
    @NotNull(message = "Price is required / कीमत आवश्यक है")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal price;
    
    @Size(max = 1000)
    private String purchaseUrl;
    
    @Size(max = 100)
    private String storeName;
    
    @Size(max = 500)
    private String imageUrl;
    
    @Min(value = 1, message = "Quantity must be at least 1")
    @Builder.Default
    private int quantityNeeded = 1;
    
    @Builder.Default
    private boolean allowGroupGifting = true;
    
    @DecimalMin(value = "100", message = "Minimum contribution must be at least ₹100")
    private BigDecimal groupGiftingMinContribution;
    
    @Builder.Default
    private ItemPriority priority = ItemPriority.NORMAL;
    
    private Integer displayOrder;
}
