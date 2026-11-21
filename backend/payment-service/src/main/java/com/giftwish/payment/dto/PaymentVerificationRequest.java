package com.giftwish.payment.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for verifying payment with Razorpay signature.
 * Razorpay हस्ताक्षर के साथ भुगतान सत्यापित करने के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentVerificationRequest {
    
    @NotBlank(message = "Razorpay order ID is required")
    private String razorpayOrderId;  // order_xyz123
    
    @NotBlank(message = "Razorpay payment ID is required")
    private String razorpayPaymentId;  // pay_xyz123
    
    @NotBlank(message = "Razorpay signature is required")
    private String razorpaySignature;
}
