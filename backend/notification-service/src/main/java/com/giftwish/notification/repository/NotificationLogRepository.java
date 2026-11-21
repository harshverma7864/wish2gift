package com.giftwish.notification.repository;

import com.giftwish.notification.entity.NotificationLog;
import com.giftwish.notification.entity.NotificationLog.NotificationStatus;
import com.giftwish.notification.entity.NotificationLog.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, UUID> {
    
    // Find by recipient
    Page<NotificationLog> findByRecipientEmailOrderByCreatedAtDesc(String email, Pageable pageable);
    
    // Find by event
    Page<NotificationLog> findByEventIdOrderByCreatedAtDesc(UUID eventId, Pageable pageable);
    
    // Find by status
    List<NotificationLog> findByStatus(NotificationStatus status);
    
    // Find pending for retry
    @Query("SELECT n FROM NotificationLog n WHERE n.status = 'FAILED' AND n.retryCount < n.maxRetries")
    List<NotificationLog> findPendingRetries(Pageable pageable);
    
    // Find by trigger
    List<NotificationLog> findByTriggerTypeAndTriggerId(String triggerType, UUID triggerId);
    
    // Count by status
    long countByStatus(NotificationStatus status);
    
    long countByEventIdAndStatus(UUID eventId, NotificationStatus status);
    
    // Stats
    @Query("SELECT n.status, COUNT(n) FROM NotificationLog n WHERE n.createdAt BETWEEN :start AND :end GROUP BY n.status")
    List<Object[]> getStatusStats(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    
    @Query("SELECT n.notificationType, COUNT(n) FROM NotificationLog n WHERE n.createdAt BETWEEN :start AND :end GROUP BY n.notificationType")
    List<Object[]> getTypeStats(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
