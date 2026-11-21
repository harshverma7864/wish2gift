package com.giftwish.payment.repository;

import com.giftwish.payment.entity.PaymentOrder;
import com.giftwish.payment.entity.PaymentOrder.OrderStatus;
import com.giftwish.payment.entity.PaymentOrder.EntityType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, UUID> {
    
    // Find by Razorpay order ID
    Optional<PaymentOrder> findByRazorpayOrderId(String razorpayOrderId);
    
    // Find by idempotency key (prevent duplicate payments)
    Optional<PaymentOrder> findByIdempotencyKey(String idempotencyKey);
    
    // Find by entity (fund or wishlist item)
    List<PaymentOrder> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(EntityType entityType, UUID entityId);
    
    // Find by event
    Page<PaymentOrder> findByEventIdOrderByCreatedAtDesc(UUID eventId, Pageable pageable);
    
    // Find by guest
    Page<PaymentOrder> findByGuestIdOrderByCreatedAtDesc(UUID guestId, Pageable pageable);
    
    Page<PaymentOrder> findByGuestEmailOrderByCreatedAtDesc(String guestEmail, Pageable pageable);
    
    // Find by host
    Page<PaymentOrder> findByHostIdOrderByCreatedAtDesc(UUID hostId, Pageable pageable);
    
    // Find by status
    List<PaymentOrder> findByStatus(OrderStatus status);
    
    Page<PaymentOrder> findByStatusOrderByCreatedAtDesc(OrderStatus status, Pageable pageable);
    
    // Find expired orders
    @Query("SELECT o FROM PaymentOrder o WHERE o.status = 'CREATED' AND o.expiresAt < :now")
    List<PaymentOrder> findExpiredOrders(@Param("now") LocalDateTime now);
    
    // Mark expired orders
    @Modifying
    @Query("UPDATE PaymentOrder o SET o.status = 'EXPIRED' WHERE o.status = 'CREATED' AND o.expiresAt < :now")
    int expireOldOrders(@Param("now") LocalDateTime now);
    
    // Total collected for entity
    @Query("SELECT COALESCE(SUM(o.baseAmount), 0) FROM PaymentOrder o " +
           "WHERE o.entityType = :entityType AND o.entityId = :entityId AND o.status = 'PAID'")
    BigDecimal getTotalCollected(@Param("entityType") EntityType entityType, @Param("entityId") UUID entityId);
    
    // Total collected for event
    @Query("SELECT COALESCE(SUM(o.baseAmount), 0) FROM PaymentOrder o " +
           "WHERE o.eventId = :eventId AND o.status = 'PAID'")
    BigDecimal getTotalCollectedForEvent(@Param("eventId") UUID eventId);
    
    // Total platform fees for event
    @Query("SELECT COALESCE(SUM(o.platformFee), 0) FROM PaymentOrder o " +
           "WHERE o.eventId = :eventId AND o.status = 'PAID'")
    BigDecimal getTotalPlatformFeesForEvent(@Param("eventId") UUID eventId);
    
    // Orders in date range
    @Query("SELECT o FROM PaymentOrder o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    List<PaymentOrder> findOrdersByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // Count by status
    long countByStatus(OrderStatus status);
    
    long countByEventIdAndStatus(UUID eventId, OrderStatus status);
}
