package com.giftwish.gift.repository;

import com.giftwish.gift.entity.FundContribution;
import com.giftwish.gift.entity.FundContribution.PaymentStatus;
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
public interface FundContributionRepository extends JpaRepository<FundContribution, UUID> {
    
    // Find by fund
    Page<FundContribution> findByFundIdOrderByContributedAtDesc(UUID fundId, Pageable pageable);
    
    List<FundContribution> findByFundIdAndPaymentStatus(UUID fundId, PaymentStatus status);
    
    // Find by guest
    List<FundContribution> findByGuestIdOrderByContributedAtDesc(UUID guestId);
    
    Page<FundContribution> findByGuestEmailOrderByContributedAtDesc(String email, Pageable pageable);
    
    // Find by payment order
    Optional<FundContribution> findByPaymentOrderId(UUID paymentOrderId);
    
    // Find by Razorpay payment ID
    Optional<FundContribution> findByRazorpayPaymentId(String razorpayPaymentId);
    
    // Recent contributions
    @Query("SELECT c FROM FundContribution c WHERE c.fund.id = :fundId AND c.paymentStatus = 'COMPLETED' " +
           "ORDER BY c.contributedAt DESC")
    List<FundContribution> findRecentContributions(@Param("fundId") UUID fundId, Pageable pageable);
    
    // Count contributions
    long countByFundId(UUID fundId);
    
    long countByFundIdAndPaymentStatus(UUID fundId, PaymentStatus status);
    
    // Sum of completed contributions
    @Query("SELECT COALESCE(SUM(c.amount), 0) FROM FundContribution c " +
           "WHERE c.fund.id = :fundId AND c.paymentStatus = 'COMPLETED'")
    BigDecimal getTotalCompletedContributions(@Param("fundId") UUID fundId);
    
    // Contributions in date range
    @Query("SELECT c FROM FundContribution c WHERE c.fund.id = :fundId " +
           "AND c.contributedAt BETWEEN :startDate AND :endDate AND c.paymentStatus = 'COMPLETED'")
    List<FundContribution> findContributionsByDateRange(
            @Param("fundId") UUID fundId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Top contributors
    @Query("SELECT c.guestEmail, SUM(c.amount) as total FROM FundContribution c " +
           "WHERE c.fund.id = :fundId AND c.paymentStatus = 'COMPLETED' AND c.isAnonymous = false " +
           "GROUP BY c.guestEmail ORDER BY total DESC")
    List<Object[]> findTopContributors(@Param("fundId") UUID fundId, Pageable pageable);
    
    // All contributions for an event
    @Query("SELECT c FROM FundContribution c WHERE c.fund.eventId = :eventId AND c.paymentStatus = 'COMPLETED' " +
           "ORDER BY c.contributedAt DESC")
    Page<FundContribution> findAllContributionsByEventId(@Param("eventId") UUID eventId, Pageable pageable);
}
