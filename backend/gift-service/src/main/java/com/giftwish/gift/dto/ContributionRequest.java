package com.giftwish.gift.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for making a contribution to a cash fund.
 * कैश फंड में योगदान करने के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContributionRequest {
    
    @NotNull(message = "Amount is required / राशि आवश्यक है")
    @DecimalMin(value = "100", message = "Minimum contribution is ₹100 / न्यूनतम योगदान ₹100 है")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal amount;
    
    @NotBlank(message = "Name is required / नाम आवश्यक है")
    @Size(max = 100)
    private String guestName;
    
    @NotBlank(message = "Email is required / ईमेल आवश्यक है")
    @Email(message = "Invalid email format / अमान्य ईमेल प्रारूप")
    private String guestEmail;
    
    @Size(max = 15)
    private String guestPhone;
    
    @Size(max = 500)
    private String message;  // Gift message
    
    @Size(max = 500)
    private String messageHindi;
    
    @Builder.Default
    private boolean anonymous = false;
}
