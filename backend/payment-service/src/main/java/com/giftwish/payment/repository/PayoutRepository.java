package com.giftwish.payment.repository;

import com.giftwish.payment.entity.Payout;
import com.giftwish.payment.entity.Payout.PayoutStatus;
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
public interface PayoutRepository extends JpaRepository<Payout, UUID> {
    
    // Find by Razorpay payout ID
    Optional<Payout> findByRazorpayPayoutId(String razorpayPayoutId);
    
    // Find by UTR number
    Optional<Payout> findByUtrNumber(String utrNumber);
    
    // Find by event
    List<Payout> findByEventIdOrderByRequestedAtDesc(UUID eventId);
    
    // Find by host
    Page<Payout> findByHostIdOrderByRequestedAtDesc(UUID hostId, Pageable pageable);
    
    // Find by fund
    List<Payout> findByFundIdOrderByRequestedAtDesc(UUID fundId);
    
    // Find by status
    Page<Payout> findByStatusOrderByRequestedAtDesc(PayoutStatus status, Pageable pageable);
    
    // Find pending payouts for processing
    @Query("SELECT p FROM Payout p WHERE p.status IN ('REQUESTED', 'PENDING') ORDER BY p.requestedAt ASC")
    List<Payout> findPendingPayouts(Pageable pageable);
    
    // Total paid out for event
    @Query("SELECT COALESCE(SUM(p.payoutAmount), 0) FROM Payout p " +
           "WHERE p.eventId = :eventId AND p.status = 'COMPLETED'")
    BigDecimal getTotalPaidOut(@Param("eventId") UUID eventId);
    
    // Total paid out for host
    @Query("SELECT COALESCE(SUM(p.payoutAmount), 0) FROM Payout p " +
           "WHERE p.hostId = :hostId AND p.status = 'COMPLETED'")
    BigDecimal getTotalPaidOutToHost(@Param("hostId") UUID hostId);
    
    // Payouts in date range
    @Query("SELECT p FROM Payout p WHERE p.requestedAt BETWEEN :startDate AND :endDate")
    List<Payout> findPayoutsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Count by status
    long countByStatus(PayoutStatus status);
    
    long countByHostIdAndStatus(UUID hostId, PayoutStatus status);
    
    // Check if payout exists for event
    boolean existsByEventIdAndStatusIn(UUID eventId, List<PayoutStatus> statuses);
}
