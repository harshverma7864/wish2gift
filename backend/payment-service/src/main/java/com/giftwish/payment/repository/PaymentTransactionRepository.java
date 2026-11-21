package com.giftwish.payment.repository;

import com.giftwish.payment.entity.PaymentTransaction;
import com.giftwish.payment.entity.PaymentTransaction.TransactionStatus;
import com.giftwish.payment.entity.PaymentTransaction.PaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, UUID> {
    
    // Find by Razorpay payment ID
    Optional<PaymentTransaction> findByRazorpayPaymentId(String razorpayPaymentId);
    
    // Find by order
    List<PaymentTransaction> findByOrderIdOrderByCreatedAtDesc(UUID orderId);
    
    // Find latest transaction for order
    Optional<PaymentTransaction> findFirstByOrderIdOrderByCreatedAtDesc(UUID orderId);
    
    // Find by status
    Page<PaymentTransaction> findByStatusOrderByCreatedAtDesc(TransactionStatus status, Pageable pageable);
    
    // Find by payment method
    Page<PaymentTransaction> findByPaymentMethodOrderByCreatedAtDesc(PaymentMethod paymentMethod, Pageable pageable);
    
    // Find successful transactions for order
    @Query("SELECT t FROM PaymentTransaction t WHERE t.order.id = :orderId AND t.status = 'CAPTURED'")
    Optional<PaymentTransaction> findSuccessfulTransaction(@Param("orderId") UUID orderId);
    
    // Transactions awaiting webhook
    @Query("SELECT t FROM PaymentTransaction t WHERE t.status = 'AUTHORIZED' AND t.webhookReceived = false " +
           "AND t.createdAt < :cutoff")
    List<PaymentTransaction> findPendingWebhooks(@Param("cutoff") LocalDateTime cutoff);
    
    // Total by payment method
    @Query("SELECT t.paymentMethod, COUNT(t), COALESCE(SUM(t.amount), 0) FROM PaymentTransaction t " +
           "WHERE t.status = 'CAPTURED' AND t.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY t.paymentMethod")
    List<Object[]> getPaymentMethodStats(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Error statistics
    @Query("SELECT t.errorCode, COUNT(t) FROM PaymentTransaction t " +
           "WHERE t.status = 'FAILED' AND t.createdAt BETWEEN :startDate AND :endDate " +
           "GROUP BY t.errorCode ORDER BY COUNT(t) DESC")
    List<Object[]> getErrorStats(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);
    
    // Count by status
    long countByStatus(TransactionStatus status);
    
    // Total captured amount in date range
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM PaymentTransaction t " +
           "WHERE t.status = 'CAPTURED' AND t.completedAt BETWEEN :startDate AND :endDate")
    BigDecimal getTotalCapturedAmount(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
}
