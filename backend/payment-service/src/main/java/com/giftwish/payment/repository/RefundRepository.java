package com.giftwish.payment.repository;

import com.giftwish.payment.entity.Refund;
import com.giftwish.payment.entity.Refund.RefundStatus;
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
public interface RefundRepository extends JpaRepository<Refund, UUID> {
    
    // Find by Razorpay refund ID
    Optional<Refund> findByRazorpayRefundId(String razorpayRefundId);
    
    // Find by transaction
    List<Refund> findByTransactionIdOrderByInitiatedAtDesc(UUID transactionId);
    
    // Find by status
    List<Refund> findByStatus(RefundStatus status);
    
    Page<Refund> findByStatusOrderByInitiatedAtDesc(RefundStatus status, Pageable pageable);
    
    // Find by initiator
    Page<Refund> findByInitiatedByOrderByInitiatedAtDesc(UUID initiatedBy, Pageable pageable);
    
    // Find pending refunds (for processing job)
    @Query("SELECT r FROM Refund r WHERE r.status = 'PENDING' ORDER BY r.initiatedAt ASC")
    List<Refund> findPendingRefunds(Pageable pageable);
    
    // Total refunded amount for a transaction
    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM Refund r " +
           "WHERE r.transaction.id = :transactionId AND r.status = 'PROCESSED'")
    BigDecimal getTotalRefundedAmount(@Param("transactionId") UUID transactionId);
    
    // Refunds in date range
    @Query("SELECT r FROM Refund r WHERE r.initiatedAt BETWEEN :startDate AND :endDate")
    List<Refund> findRefundsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Count by status
    long countByStatus(RefundStatus status);
}
