package com.giftwish.payment.service;

import com.giftwish.common.dto.PagedResponse;
import com.giftwish.common.exception.BadRequestException;
import com.giftwish.common.exception.PaymentException;
import com.giftwish.common.exception.ResourceNotFoundException;
import com.giftwish.payment.dto.*;
import com.giftwish.payment.entity.PaymentOrder;
import com.giftwish.payment.entity.PaymentOrder.OrderStatus;
import com.giftwish.payment.entity.PaymentTransaction;
import com.giftwish.payment.entity.PaymentTransaction.TransactionStatus;
import com.giftwish.payment.entity.PaymentTransaction.PaymentMethod;
import com.giftwish.payment.repository.PaymentOrderRepository;
import com.giftwish.payment.repository.PaymentTransactionRepository;
import com.razorpay.Order;
import com.razorpay.Payment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for payment operations.
 * भुगतान ऑपरेशन के लिए सेवा
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {
    
    private final PaymentOrderRepository orderRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final RazorpayService razorpayService;
    
    @Value("${giftwish.fees.platform-rate:0.025}")
    private BigDecimal platformFeeRate;
    
    @Value("${giftwish.fees.gateway-rate:0.02}")
    private BigDecimal gatewayFeeRate;
    
    @Value("${giftwish.fees.gst-rate:0.18}")
    private BigDecimal gstRate;
    
    /**
     * Create a payment order.
     * भुगतान ऑर्डर बनाएं
     */
    @Transactional
    public PaymentOrderResponse createOrder(UUID guestId, PaymentOrderRequest request) {
        log.info("Creating payment order for entity: {} - {}", request.getEntityType(), request.getEntityId());
        
        // Check for duplicate (idempotency)
        if (request.getIdempotencyKey() != null) {
            var existing = orderRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) {
                log.info("Returning existing order for idempotency key: {}", request.getIdempotencyKey());
                return PaymentOrderResponse.fromEntity(existing.get());
            }
        }
        
        // Calculate fees
        BigDecimal baseAmount = request.getAmount();
        BigDecimal platformFee = baseAmount.multiply(platformFeeRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal gatewayFee = baseAmount.multiply(gatewayFeeRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalFees = platformFee.add(gatewayFee);
        BigDecimal gstAmount = totalFees.multiply(gstRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = baseAmount.add(platformFee).add(gatewayFee).add(gstAmount);
        
        // Create internal order first
        PaymentOrder order = PaymentOrder.builder()
                .entityType(request.getEntityType())
                .entityId(request.getEntityId())
                .entityName(request.getEntityName())
                .eventId(request.getEventId())
                .hostId(request.getHostId())
                .baseAmount(baseAmount)
                .platformFee(platformFee)
                .gatewayFee(gatewayFee)
                .gstAmount(gstAmount)
                .totalAmount(totalAmount)
                .guestId(guestId)
                .guestName(request.getGuestName())
                .guestEmail(request.getGuestEmail())
                .guestPhone(request.getGuestPhone())
                .message(request.getMessage())
                .isAnonymous(request.isAnonymous())
                .idempotencyKey(request.getIdempotencyKey())
                .status(OrderStatus.CREATED)
                .build();
        
        order = orderRepository.save(order);
        
        // Create Razorpay order
        try {
            String receipt = "GW_" + order.getId().toString().substring(0, 8).toUpperCase();
            
            JSONObject notes = new JSONObject();
            notes.put("order_id", order.getId().toString());
            notes.put("entity_type", request.getEntityType().name());
            notes.put("entity_id", request.getEntityId().toString());
            notes.put("event_id", request.getEventId().toString());
            
            Order razorpayOrder = razorpayService.createOrder(
                    totalAmount, 
                    "INR", 
                    receipt, 
                    notes
            );
            
            order.setRazorpayOrderId(razorpayOrder.get("id"));
            order.setRazorpayReceipt(receipt);
            order = orderRepository.save(order);
            
            log.info("Payment order created: {} with Razorpay order: {}", order.getId(), order.getRazorpayOrderId());
            
        } catch (Exception e) {
            log.error("Failed to create Razorpay order: {}", e.getMessage());
            order.setStatus(OrderStatus.FAILED);
            orderRepository.save(order);
            throw new PaymentException(
                    "Failed to create payment order. Please try again.",
                    "भुगतान ऑर्डर बनाने में विफल। कृपया पुनः प्रयास करें।",
                    "ORDER_CREATION_FAILED"
            );
        }
        
        return PaymentOrderResponse.fromEntity(order);
    }
    
    /**
     * Verify payment after completion.
     * पूर्ण होने के बाद भुगतान सत्यापित करें
     */
    @Transactional
    public PaymentOrderResponse verifyPayment(PaymentVerificationRequest request) {
        log.info("Verifying payment for order: {}", request.getRazorpayOrderId());
        
        // Find order
        PaymentOrder order = orderRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment order not found",
                        "भुगतान ऑर्डर नहीं मिला"
                ));
        
        // Check if already processed
        if (order.getStatus() == OrderStatus.PAID) {
            return PaymentOrderResponse.fromEntity(order);
        }
        
        // Verify signature
        boolean isValid = razorpayService.verifyPaymentSignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature()
        );
        
        if (!isValid) {
            log.warn("Invalid payment signature for order: {}", order.getId());
            throw new PaymentException(
                    "Payment verification failed. Invalid signature.",
                    "भुगतान सत्यापन विफल। अमान्य हस्ताक्षर।",
                    "INVALID_SIGNATURE"
            );
        }
        
        // Fetch payment details from Razorpay
        Payment payment = razorpayService.fetchPayment(request.getRazorpayPaymentId());
        
        // Create transaction record
        PaymentTransaction transaction = PaymentTransaction.builder()
                .order(order)
                .razorpayPaymentId(request.getRazorpayPaymentId())
                .razorpaySignature(request.getRazorpaySignature())
                .amount(order.getTotalAmount())
                .status(TransactionStatus.CAPTURED)
                .completedAt(LocalDateTime.now())
                .build();
        
        // Extract payment method details
        extractPaymentMethodDetails(transaction, payment);
        
        transaction = transactionRepository.save(transaction);
        
        // Update order status
        order.setStatus(OrderStatus.PAID);
        order.setPaidAt(LocalDateTime.now());
        order = orderRepository.save(order);
        
        log.info("Payment verified successfully: {} - {}", order.getId(), request.getRazorpayPaymentId());
        
        // TODO: Publish Kafka event for gift-service to update fund/contribution
        
        return PaymentOrderResponse.fromEntity(order);
    }
    
    /**
     * Get order by ID.
     * ID द्वारा ऑर्डर प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PaymentOrderResponse getOrderById(UUID orderId) {
        PaymentOrder order = findOrderOrThrow(orderId);
        return PaymentOrderResponse.fromEntity(order);
    }
    
    /**
     * Get order by Razorpay order ID.
     * Razorpay ऑर्डर ID द्वारा ऑर्डर प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PaymentOrderResponse getOrderByRazorpayId(String razorpayOrderId) {
        PaymentOrder order = orderRepository.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment order not found",
                        "भुगतान ऑर्डर नहीं मिला"
                ));
        return PaymentOrderResponse.fromEntity(order);
    }
    
    /**
     * Get orders for an event.
     * इवेंट के ऑर्डर प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PagedResponse<PaymentOrderResponse> getOrdersByEventId(UUID eventId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PaymentOrder> orders = orderRepository.findByEventIdOrderByCreatedAtDesc(eventId, pageable);
        
        List<PaymentOrderResponse> content = orders.getContent().stream()
                .map(PaymentOrderResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, orders.getTotalElements());
    }
    
    /**
     * Get orders for a guest.
     * अतिथि के ऑर्डर प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PagedResponse<PaymentOrderResponse> getOrdersByGuestEmail(String email, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PaymentOrder> orders = orderRepository.findByGuestEmailOrderByCreatedAtDesc(email, pageable);
        
        List<PaymentOrderResponse> content = orders.getContent().stream()
                .map(PaymentOrderResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, orders.getTotalElements());
    }
    
    /**
     * Get Razorpay key for frontend.
     * फ्रंटएंड के लिए Razorpay कुंजी प्राप्त करें
     */
    public String getRazorpayKeyId() {
        return razorpayService.getKeyId();
    }
    
    /**
     * Scheduled job to expire old orders.
     * पुराने ऑर्डर समाप्त करने के लिए शेड्यूल्ड जॉब
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    @Transactional
    public void expireOldOrders() {
        int expiredCount = orderRepository.expireOldOrders(LocalDateTime.now());
        if (expiredCount > 0) {
            log.info("Expired {} old payment orders", expiredCount);
        }
    }
    
    // ===== Helper Methods =====
    
    private PaymentOrder findOrderOrThrow(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment order not found: " + orderId,
                        "भुगतान ऑर्डर नहीं मिला: " + orderId
                ));
    }
    
    private void extractPaymentMethodDetails(PaymentTransaction transaction, Payment payment) {
        try {
            String method = payment.get("method");
            
            if (method != null) {
                switch (method) {
                    case "upi" -> {
                        transaction.setPaymentMethod(PaymentMethod.UPI);
                        if (payment.has("vpa")) {
                            transaction.setUpiVpa(payment.get("vpa"));
                        }
                    }
                    case "card" -> {
                        transaction.setPaymentMethod(PaymentMethod.CARD);
                        JSONObject card = payment.get("card");
                        if (card != null) {
                            transaction.setCardLast4(card.optString("last4"));
                            transaction.setCardNetwork(card.optString("network"));
                            transaction.setCardType(card.optString("type"));
                            transaction.setCardIssuer(card.optString("issuer"));
                        }
                    }
                    case "netbanking" -> {
                        transaction.setPaymentMethod(PaymentMethod.NETBANKING);
                        transaction.setBankName(payment.get("bank"));
                    }
                    case "wallet" -> {
                        transaction.setPaymentMethod(PaymentMethod.WALLET);
                        transaction.setWalletName(payment.get("wallet"));
                    }
                    default -> transaction.setPaymentMethod(PaymentMethod.OTHER);
                }
            }
        } catch (Exception e) {
            log.warn("Could not extract payment method details: {}", e.getMessage());
        }
    }
}
