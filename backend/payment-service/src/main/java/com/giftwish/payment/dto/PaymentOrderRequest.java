package com.giftwish.payment.dto;

import com.giftwish.payment.entity.PaymentOrder.EntityType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for creating a payment order.
 * भुगतान ऑर्डर बनाने के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrderRequest {
    
    @NotNull(message = "Entity type is required")
    private EntityType entityType;
    
    @NotNull(message = "Entity ID is required")
    private UUID entityId;
    
    @NotNull(message = "Event ID is required")
    private UUID eventId;
    
    private UUID hostId;
    
    @NotBlank(message = "Entity name is required")
    @Size(max = 200)
    private String entityName;  // "Honeymoon Fund" for display
    
    @NotNull(message = "Amount is required / राशि आवश्यक है")
    @DecimalMin(value = "100", message = "Minimum amount is ₹100 / न्यूनतम राशि ₹100 है")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal amount;
    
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
    private String message;  // Gift message
    
    @Builder.Default
    private boolean anonymous = false;
    
    // Idempotency (prevent duplicate payments)
    private String idempotencyKey;
}
