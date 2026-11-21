package com.giftwish.gift.dto;

import com.giftwish.gift.entity.CashFund;
import com.giftwish.gift.entity.CashFund.FundType;
import com.giftwish.gift.entity.CashFund.FundStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for cash fund details.
 * कैश फंड विवरण के लिए Response DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashFundResponse {
    
    private UUID id;
    private UUID eventId;
    private UUID hostId;
    
    // Fund details
    private String name;
    private String nameHindi;
    private String description;
    private String descriptionHindi;
    private FundType fundType;
    private String fundTypeDisplay;
    private String fundTypeDisplayHindi;
    private String coverImageUrl;
    
    // Financial
    private BigDecimal targetAmount;
    private String targetAmountFormatted;
    private BigDecimal currentAmount;
    private String currentAmountFormatted;
    private BigDecimal minimumContribution;
    private String minimumContributionFormatted;
    private BigDecimal remainingAmount;
    private String remainingAmountFormatted;
    private int progressPercentage;
    private String currency;
    
    // Settings
    private boolean allowOverfunding;
    private boolean showProgress;
    private boolean showContributors;
    private boolean showAmounts;
    private boolean allowAnonymous;
    
    // Status
    private FundStatus status;
    private String statusDisplay;
    private String statusDisplayHindi;
    private boolean targetReached;
    private boolean canAcceptContribution;
    
    // Statistics
    private int contributorCount;
    private LocalDateTime lastContributionAt;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // ===== Factory Method =====
    
    public static CashFundResponse fromEntity(CashFund fund) {
        return CashFundResponse.builder()
                .id(fund.getId())
                .eventId(fund.getEventId())
                .hostId(fund.getHostId())
                .name(fund.getName())
                .nameHindi(fund.getNameHindi())
                .description(fund.getDescription())
                .descriptionHindi(fund.getDescriptionHindi())
                .fundType(fund.getFundType())
                .fundTypeDisplay(getFundTypeDisplay(fund.getFundType()))
                .fundTypeDisplayHindi(getFundTypeDisplayHindi(fund.getFundType()))
                .coverImageUrl(fund.getCoverImageUrl())
                .targetAmount(fund.getTargetAmount())
                .targetAmountFormatted(formatAmount(fund.getTargetAmount()))
                .currentAmount(fund.getCurrentAmount())
                .currentAmountFormatted(formatAmount(fund.getCurrentAmount()))
                .minimumContribution(fund.getMinimumContribution())
                .minimumContributionFormatted(formatAmount(fund.getMinimumContribution()))
                .remainingAmount(fund.getRemainingAmount())
                .remainingAmountFormatted(formatAmount(fund.getRemainingAmount()))
                .progressPercentage(fund.getProgressPercentage())
                .currency(fund.getCurrency())
                .allowOverfunding(fund.isAllowOverfunding())
                .showProgress(fund.isShowProgress())
                .showContributors(fund.isShowContributors())
                .showAmounts(fund.isShowAmounts())
                .allowAnonymous(fund.isAllowAnonymous())
                .status(fund.getStatus())
                .statusDisplay(getStatusDisplay(fund.getStatus()))
                .statusDisplayHindi(getStatusDisplayHindi(fund.getStatus()))
                .targetReached(fund.isTargetReached())
                .canAcceptContribution(fund.canAcceptContribution())
                .contributorCount(fund.getContributorCount())
                .lastContributionAt(fund.getLastContributionAt())
                .createdAt(fund.getCreatedAt())
                .updatedAt(fund.getUpdatedAt())
                .build();
    }
    
    private static String formatAmount(BigDecimal amount) {
        if (amount == null) return "₹0";
        return "₹" + String.format("%,.0f", amount);
    }
    
    private static String getFundTypeDisplay(FundType type) {
        return switch (type) {
            case HONEYMOON -> "Honeymoon Fund";
            case HOME -> "Home Fund";
            case DATE_NIGHT -> "Date Night Fund";
            case CAR -> "Car Fund";
            case EDUCATION -> "Education Fund";
            case BABY -> "Baby Fund";
            case RENOVATION -> "Renovation Fund";
            case EXPERIENCE -> "Experience Fund";
            case CHARITY -> "Charity";
            case CUSTOM -> "Custom Fund";
        };
    }
    
    private static String getFundTypeDisplayHindi(FundType type) {
        return switch (type) {
            case HONEYMOON -> "हनीमून फंड";
            case HOME -> "घर फंड";
            case DATE_NIGHT -> "डेट नाइट फंड";
            case CAR -> "कार फंड";
            case EDUCATION -> "शिक्षा फंड";
            case BABY -> "बेबी फंड";
            case RENOVATION -> "रेनोवेशन फंड";
            case EXPERIENCE -> "अनुभव फंड";
            case CHARITY -> "दान";
            case CUSTOM -> "कस्टम फंड";
        };
    }
    
    private static String getStatusDisplay(FundStatus status) {
        return switch (status) {
            case ACTIVE -> "Active";
            case PAUSED -> "Paused";
            case COMPLETED -> "Completed";
            case WITHDRAWN -> "Withdrawn";
            case CANCELLED -> "Cancelled";
        };
    }
    
    private static String getStatusDisplayHindi(FundStatus status) {
        return switch (status) {
            case ACTIVE -> "सक्रिय";
            case PAUSED -> "रुका हुआ";
            case COMPLETED -> "पूर्ण";
            case WITHDRAWN -> "निकाला गया";
            case CANCELLED -> "रद्द";
        };
    }
}
