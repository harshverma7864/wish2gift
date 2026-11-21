package com.giftwish.gift.repository;

import com.giftwish.gift.entity.CashFund;
import com.giftwish.gift.entity.CashFund.FundStatus;
import com.giftwish.gift.entity.CashFund.FundType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Repository
public interface CashFundRepository extends JpaRepository<CashFund, UUID> {
    
    // Find by event
    List<CashFund> findByEventIdOrderByCreatedAtDesc(UUID eventId);
    
    List<CashFund> findByEventIdAndStatus(UUID eventId, FundStatus status);
    
    // Find by host
    Page<CashFund> findByHostIdOrderByCreatedAtDesc(UUID hostId, Pageable pageable);
    
    // Find by type
    List<CashFund> findByEventIdAndFundType(UUID eventId, FundType fundType);
    
    // Active funds for an event
    @Query("SELECT f FROM CashFund f WHERE f.eventId = :eventId AND f.status = 'ACTIVE' ORDER BY f.createdAt DESC")
    List<CashFund> findActiveFundsByEventId(@Param("eventId") UUID eventId);
    
    // Count by event
    long countByEventId(UUID eventId);
    
    long countByEventIdAndStatus(UUID eventId, FundStatus status);
    
    // Total collected for event
    @Query("SELECT COALESCE(SUM(f.currentAmount), 0) FROM CashFund f WHERE f.eventId = :eventId")
    BigDecimal getTotalCollectedByEventId(@Param("eventId") UUID eventId);
    
    // Total target for event
    @Query("SELECT COALESCE(SUM(f.targetAmount), 0) FROM CashFund f WHERE f.eventId = :eventId AND f.status = 'ACTIVE'")
    BigDecimal getTotalTargetByEventId(@Param("eventId") UUID eventId);
    
    // Funds nearing target (>80% complete)
    @Query("SELECT f FROM CashFund f WHERE f.eventId = :eventId AND f.status = 'ACTIVE' " +
           "AND (f.currentAmount / f.targetAmount) >= 0.8")
    List<CashFund> findFundsNearingTarget(@Param("eventId") UUID eventId);
}
