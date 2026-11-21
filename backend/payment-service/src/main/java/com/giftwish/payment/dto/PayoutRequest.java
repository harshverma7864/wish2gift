package com.giftwish.payment.dto;

import com.giftwish.payment.entity.Payout.PayoutMode;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for requesting a payout to host.
 * होस्ट को पेआउट अनुरोध के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayoutRequest {
    
    @NotNull(message = "Event ID is required")
    private UUID eventId;
    
    private UUID fundId;  // Optional - for specific fund payout
    
    // Amount (if not specified, withdraws all available)
    @DecimalMin(value = "100", message = "Minimum payout is ₹100")
    private BigDecimal amount;
    
    // Bank details
    @NotBlank(message = "Bank account number is required / बैंक खाता नंबर आवश्यक है")
    @Pattern(regexp = "^\\d{9,18}$", message = "Invalid account number")
    private String bankAccountNumber;
    
    @NotBlank(message = "IFSC code is required / IFSC कोड आवश्यक है")
    @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$", message = "Invalid IFSC code")
    private String bankIfsc;
    
    @NotBlank(message = "Bank name is required")
    @Size(max = 100)
    private String bankName;
    
    @NotBlank(message = "Account holder name is required / खाता धारक का नाम आवश्यक है")
    @Size(max = 100)
    private String accountHolderName;
    
    @Pattern(regexp = "^(savings|current)$", message = "Account type must be 'savings' or 'current'")
    @Builder.Default
    private String accountType = "savings";
    
    // Alternative: UPI
    @Pattern(regexp = "^[\\w.-]+@[\\w.-]+$", message = "Invalid UPI VPA")
    private String upiVpa;
    
    @Builder.Default
    private PayoutMode mode = PayoutMode.NEFT;
}
