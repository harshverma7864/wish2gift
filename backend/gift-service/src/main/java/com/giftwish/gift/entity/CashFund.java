package com.giftwish.gift.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * CashFund entity - Represents a cash contribution pool.
 * Examples: Honeymoon Fund, Home Fund, Date Night Fund
 * 
 * This is the feature you specifically asked about - where guests can
 * contribute any amount towards a goal (like ₹4 Lakh for Maldives trip).
 */
@Entity
@Table(name = "cash_funds", indexes = {
    @Index(name = "idx_fund_event", columnList = "event_id"),
    @Index(name = "idx_fund_status", columnList = "status"),
    @Index(name = "idx_fund_type", columnList = "fund_type")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashFund {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    // ===== Event Reference =====
    
    @Column(name = "event_id", nullable = false)
    private UUID eventId;
    
    @Column(name = "host_id", nullable = false)
    private UUID hostId;
    
    // ===== Fund Details =====
    
    @Column(nullable = false, length = 200)
    private String name;  // "Honeymoon in Maldives"
    
    @Column(name = "name_hindi", length = 200)
    private String nameHindi;  // "मालदीव में हनीमून"
    
    @Column(length = 2000)
    private String description;
    
    @Column(name = "description_hindi", length = 2000)
    private String descriptionHindi;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "fund_type", nullable = false, length = 30)
    private FundType fundType;
    
    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;
    
    // ===== Financial Details =====
    
    @Column(name = "target_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal targetAmount;  // ₹4,00,000
    
    @Column(name = "current_amount", precision = 12, scale = 2)
    @Builder.Default
    private BigDecimal currentAmount = BigDecimal.ZERO;
    
    @Column(name = "minimum_contribution", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal minimumContribution = new BigDecimal("500");  // Default ₹500
    
    @Column(length = 3)
    @Builder.Default
    private String currency = "INR";
    
    // ===== Settings =====
    
    @Column(name = "allow_overfunding")
    @Builder.Default
    private boolean allowOverfunding = true;  // Allow contributions beyond target
    
    @Column(name = "show_progress")
    @Builder.Default
    private boolean showProgress = true;  // Show progress bar to guests
    
    @Column(name = "show_contributors")
    @Builder.Default
    private boolean showContributors = true;  // Show contributor names
    
    @Column(name = "show_amounts")
    @Builder.Default
    private boolean showAmounts = false;  // Show individual amounts (privacy)
    
    @Column(name = "allow_anonymous")
    @Builder.Default
    private boolean allowAnonymous = true;  // Let guests contribute anonymously
    
    // ===== Status =====
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private FundStatus status = FundStatus.ACTIVE;
    
    // ===== Statistics =====
    
    @Column(name = "contributor_count")
    @Builder.Default
    private int contributorCount = 0;
    
    @Column(name = "last_contribution_at")
    private LocalDateTime lastContributionAt;
    
    // ===== Relationships =====
    
    @OneToMany(mappedBy = "fund", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<FundContribution> contributions = new ArrayList<>();
    
    // ===== Timestamps =====
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // ===== Enums =====
    
    public enum FundType {
        HONEYMOON,      // हनीमून फंड
        HOME,           // घर फंड
        DATE_NIGHT,     // डेट नाइट फंड
        CAR,            // कार फंड
        EDUCATION,      // शिक्षा फंड
        BABY,           // बेबी फंड
        RENOVATION,     // रेनोवेशन फंड
        EXPERIENCE,     // अनुभव फंड
        CHARITY,        // दान
        CUSTOM          // कस्टम
    }
    
    public enum FundStatus {
        ACTIVE,         // Accepting contributions
        PAUSED,         // Temporarily paused
        COMPLETED,      // Target reached & closed
        WITHDRAWN,      // Funds withdrawn by host
        CANCELLED       // Fund cancelled
    }
    
    // ===== Helper Methods =====
    
    public int getProgressPercentage() {
        if (targetAmount.compareTo(BigDecimal.ZERO) == 0) return 0;
        return currentAmount.multiply(BigDecimal.valueOf(100))
                .divide(targetAmount, 0, java.math.RoundingMode.FLOOR)
                .intValue();
    }
    
    public BigDecimal getRemainingAmount() {
        BigDecimal remaining = targetAmount.subtract(currentAmount);
        return remaining.compareTo(BigDecimal.ZERO) > 0 ? remaining : BigDecimal.ZERO;
    }
    
    public boolean isTargetReached() {
        return currentAmount.compareTo(targetAmount) >= 0;
    }
    
    public boolean canAcceptContribution() {
        if (status != FundStatus.ACTIVE) return false;
        if (isTargetReached() && !allowOverfunding) return false;
        return true;
    }
    
    /**
     * Check if a milestone was reached (25%, 50%, 75%, 100%)
     */
    public int getMilestoneReached() {
        int percentage = getProgressPercentage();
        if (percentage >= 100) return 100;
        if (percentage >= 75) return 75;
        if (percentage >= 50) return 50;
        if (percentage >= 25) return 25;
        return 0;
    }
    
    public void addContribution(BigDecimal amount) {
        this.currentAmount = this.currentAmount.add(amount);
        this.contributorCount++;
        this.lastContributionAt = LocalDateTime.now();
    }
}
