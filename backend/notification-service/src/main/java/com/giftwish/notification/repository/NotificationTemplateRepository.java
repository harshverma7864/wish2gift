package com.giftwish.notification.repository;

import com.giftwish.notification.entity.NotificationTemplate;
import com.giftwish.notification.entity.NotificationTemplate.TemplateType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, UUID> {
    
    Optional<NotificationTemplate> findByTemplateCode(String templateCode);
    
    Optional<NotificationTemplate> findByTemplateCodeAndIsActiveTrue(String templateCode);
    
    List<NotificationTemplate> findByTemplateType(TemplateType templateType);
    
    List<NotificationTemplate> findByIsActiveTrue();
    
    boolean existsByTemplateCode(String templateCode);
}
