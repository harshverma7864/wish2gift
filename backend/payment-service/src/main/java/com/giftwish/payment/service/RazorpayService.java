package com.giftwish.payment.service;

import com.giftwish.common.exception.PaymentException;
import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.util.Formatter;

/**
 * Service for Razorpay payment gateway integration.
 * Razorpay पेमेंट गेटवे इंटीग्रेशन के लिए सेवा
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RazorpayService {
    
    @Value("${razorpay.key-id}")
    private String keyId;
    
    @Value("${razorpay.key-secret}")
    private String keySecret;
    
    private RazorpayClient razorpayClient;
    
    private RazorpayClient getClient() {
        if (razorpayClient == null) {
            try {
                razorpayClient = new RazorpayClient(keyId, keySecret);
            } catch (RazorpayException e) {
                throw new PaymentException(
                        "Failed to initialize Razorpay client",
                        "Razorpay क्लाइंट आरंभ करने में विफल",
                        "RAZORPAY_INIT_FAILED"
                );
            }
        }
        return razorpayClient;
    }
    
    /**
     * Create a Razorpay order.
     * Razorpay ऑर्डर बनाएं
     */
    public Order createOrder(BigDecimal amount, String currency, String receipt, JSONObject notes) {
        try {
            // Convert to paise (Razorpay uses smallest currency unit)
            long amountInPaise = amount.multiply(BigDecimal.valueOf(100)).longValue();
            
            JSONObject options = new JSONObject();
            options.put("amount", amountInPaise);
            options.put("currency", currency);
            options.put("receipt", receipt);
            options.put("notes", notes);
            
            Order order = getClient().orders.create(options);
            log.info("Razorpay order created: {}", String.valueOf(order.get("id")));
            
            return order;
        } catch (RazorpayException e) {
            log.error("Failed to create Razorpay order: {}", e.getMessage());
            throw new PaymentException(
                    "Failed to create payment order: " + e.getMessage(),
                    "भुगतान ऑर्डर बनाने में विफल: " + e.getMessage(),
                    "ORDER_CREATION_FAILED"
            );
        }
    }
    
    /**
     * Fetch payment details from Razorpay.
     * Razorpay से भुगतान विवरण प्राप्त करें
     */
    public Payment fetchPayment(String paymentId) {
        try {
            Payment payment = getClient().payments.fetch(paymentId);
            return payment;
        } catch (RazorpayException e) {
            log.error("Failed to fetch payment {}: {}", paymentId, e.getMessage());
            throw new PaymentException(
                    "Failed to fetch payment details",
                    "भुगतान विवरण प्राप्त करने में विफल",
                    "PAYMENT_FETCH_FAILED"
            );
        }
    }
    
    /**
     * Capture a payment (auto-capture is usually enabled).
     * भुगतान कैप्चर करें
     */
    public Payment capturePayment(String paymentId, BigDecimal amount, String currency) {
        try {
            long amountInPaise = amount.multiply(BigDecimal.valueOf(100)).longValue();
            
            JSONObject options = new JSONObject();
            options.put("amount", amountInPaise);
            options.put("currency", currency);
            
            Payment payment = getClient().payments.capture(paymentId, options);
            log.info("Payment captured: {}", paymentId);
            
            return payment;
        } catch (RazorpayException e) {
            log.error("Failed to capture payment {}: {}", paymentId, e.getMessage());
            throw new PaymentException(
                    "Failed to capture payment",
                    "भुगतान कैप्चर करने में विफल",
                    "CAPTURE_FAILED"
            );
        }
    }
    
    /**
     * Initiate a refund.
     * रिफंड शुरू करें
     */
    public Refund createRefund(String paymentId, BigDecimal amount, JSONObject notes, boolean instant) {
        try {
            long amountInPaise = amount.multiply(BigDecimal.valueOf(100)).longValue();
            
            JSONObject options = new JSONObject();
            options.put("payment_id", paymentId);
            options.put("amount", amountInPaise);
            options.put("notes", notes);
            
            if (instant) {
                options.put("speed", "optimum");
            }
            
            Refund refund = getClient().payments.refund(paymentId, options);
            log.info("Refund initiated: {} for payment: {}", refund.get("id"), paymentId);
            
            return refund;
        } catch (RazorpayException e) {
            log.error("Failed to create refund for payment {}: {}", paymentId, e.getMessage());
            throw new PaymentException(
                    "Failed to initiate refund: " + e.getMessage(),
                    "रिफंड शुरू करने में विफल: " + e.getMessage(),
                    "REFUND_FAILED"
            );
        }
    }
    
    /**
     * Fetch refund details.
     * रिफंड विवरण प्राप्त करें
     */
    public Refund fetchRefund(String refundId) {
        try {
            return getClient().refunds.fetch(refundId);
        } catch (RazorpayException e) {
            log.error("Failed to fetch refund {}: {}", refundId, e.getMessage());
            throw new PaymentException(
                    "Failed to fetch refund details",
                    "रिफंड विवरण प्राप्त करने में विफल",
                    "REFUND_FETCH_FAILED"
            );
        }
    }
    
    /**
     * Verify payment signature (Webhook/Checkout verification).
     * भुगतान हस्ताक्षर सत्यापित करें
     */
    public boolean verifyPaymentSignature(String orderId, String paymentId, String signature) {
        try {
            String payload = orderId + "|" + paymentId;
            String generatedSignature = hmacSha256(payload, keySecret);
            
            boolean isValid = generatedSignature.equals(signature);
            log.info("Signature verification for order {}: {}", orderId, isValid ? "VALID" : "INVALID");
            
            return isValid;
        } catch (Exception e) {
            log.error("Signature verification failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Verify webhook signature.
     * वेबहुक हस्ताक्षर सत्यापित करें
     */
    public boolean verifyWebhookSignature(String payload, String signature, String webhookSecret) {
        try {
            String generatedSignature = hmacSha256(payload, webhookSecret);
            return generatedSignature.equals(signature);
        } catch (Exception e) {
            log.error("Webhook signature verification failed: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Get Razorpay key ID (for frontend).
     * Razorpay कुंजी ID प्राप्त करें
     */
    public String getKeyId() {
        return keyId;
    }
    
    // ===== Helper Methods =====
    
    private String hmacSha256(String data, String secret) throws Exception {
        SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hash = mac.doFinal(data.getBytes());
        return toHexString(hash);
    }
    
    private String toHexString(byte[] bytes) {
        Formatter formatter = new Formatter();
        for (byte b : bytes) {
            formatter.format("%02x", b);
        }
        String result = formatter.toString();
        formatter.close();
        return result;
    }
}
