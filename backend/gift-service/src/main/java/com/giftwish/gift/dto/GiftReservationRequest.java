package com.giftwish.gift.dto;

import com.giftwish.gift.entity.GiftReservation.ReservationType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for reserving a wishlist item.
 * विशलिस्ट आइटम आरक्षित करने के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GiftReservationRequest {
    
    @NotNull(message = "Wishlist item ID is required")
    private UUID wishlistItemId;
    
    @NotNull(message = "Reservation type is required")
    private ReservationType reservationType;
    
    // For full reservations
    @Min(value = 1, message = "Quantity must be at least 1")
    @Builder.Default
    private int quantity = 1;
    
    // For group gifting
    @DecimalMin(value = "100", message = "Contribution must be at least ₹100")
    private BigDecimal contributionAmount;
    
    // Guest info
    @NotBlank(message = "Name is required / नाम आवश्यक है")
    @Size(max = 100)
    private String guestName;
    
    @NotBlank(message = "Email is required / ईमेल आवश्यक है")
    @Email(message = "Invalid email format")
    private String guestEmail;
    
    @Size(max = 15)
    private String guestPhone;
    
    @Size(max = 500)
    private String message;
    
    @Builder.Default
    private boolean anonymous = false;
}
