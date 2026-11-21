package com.giftwish.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown for payment-related errors.
 * HTTP Status: 402 Payment Required or 500 based on error type
 */
public class PaymentException extends GiftWishException {
    
    public PaymentException(String message, String messageHindi, String errorCode) {
        super(message, messageHindi, HttpStatus.INTERNAL_SERVER_ERROR, errorCode);
    }
    
    public PaymentException(String message, String messageHindi, String errorCode, Throwable cause) {
        super(message, messageHindi, HttpStatus.INTERNAL_SERVER_ERROR, errorCode, cause);
    }
    
    public static PaymentException gatewayError(String details) {
        return new PaymentException(
            "Payment gateway error. Please try again.",
            "भुगतान गेटवे में त्रुटि। कृपया पुनः प्रयास करें।",
            "PAYMENT_GATEWAY_ERROR"
        );
    }
    
    public static PaymentException verificationFailed() {
        return new PaymentException(
            "Payment verification failed. Please contact support.",
            "भुगतान सत्यापन विफल। कृपया सहायता से संपर्क करें।",
            "PAYMENT_VERIFICATION_FAILED"
        );
    }
    
    public static PaymentException insufficientFunds() {
        return new PaymentException(
            "Insufficient funds. Please try a different payment method.",
            "अपर्याप्त धनराशि। कृपया कोई अन्य भुगतान विधि आज़माएं।",
            "INSUFFICIENT_FUNDS"
        );
    }
    
    public static PaymentException duplicatePayment() {
        return new PaymentException(
            "Duplicate payment detected. Your previous payment was successful.",
            "दोहरा भुगतान पाया गया। आपका पिछला भुगतान सफल रहा।",
            "DUPLICATE_PAYMENT"
        );
    }
}
