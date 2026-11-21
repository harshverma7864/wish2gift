package com.giftwish.payment.dto;

import com.giftwish.payment.entity.Refund.RefundReason;
import com.giftwish.payment.entity.Refund.RefundSpeed;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for initiating a refund.
 * रिफंड शुरू करने के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundRequest {
    
    @NotNull(message = "Transaction ID is required")
    private UUID transactionId;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "1", message = "Amount must be at least ₹1")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal amount;
    
    @NotNull(message = "Refund reason is required / रिफंड कारण आवश्यक है")
    private RefundReason refundReason;
    
    @Size(max = 500)
    private String reasonDescription;
    
    @Size(max = 1000)
    private String notes;
    
    @Builder.Default
    private RefundSpeed speed = RefundSpeed.NORMAL;
}
