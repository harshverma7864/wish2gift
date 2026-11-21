package com.giftwish.gift.dto;

import com.giftwish.gift.entity.CashFund.FundType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for creating/updating cash funds.
 * कैश फंड बनाने/अपडेट करने के लिए Request DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CashFundRequest {
    
    @NotBlank(message = "Fund name is required / फंड का नाम आवश्यक है")
    @Size(max = 200)
    private String name;
    
    @Size(max = 200)
    private String nameHindi;
    
    @Size(max = 2000)
    private String description;
    
    @Size(max = 2000)
    private String descriptionHindi;
    
    @NotNull(message = "Fund type is required / फंड प्रकार आवश्यक है")
    private FundType fundType;
    
    @Size(max = 500)
    private String coverImageUrl;
    
    @NotNull(message = "Target amount is required / लक्ष्य राशि आवश्यक है")
    @DecimalMin(value = "1000", message = "Target amount must be at least ₹1,000 / लक्ष्य राशि कम से कम ₹1,000 होनी चाहिए")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal targetAmount;
    
    @DecimalMin(value = "100", message = "Minimum contribution must be at least ₹100")
    @Builder.Default
    private BigDecimal minimumContribution = new BigDecimal("500");
    
    @Builder.Default
    private boolean allowOverfunding = true;
    
    @Builder.Default
    private boolean showProgress = true;
    
    @Builder.Default
    private boolean showContributors = true;
    
    @Builder.Default
    private boolean showAmounts = false;
    
    @Builder.Default
    private boolean allowAnonymous = true;
}
