package com.giftwish.gift.service;

import com.giftwish.common.dto.PagedResponse;
import com.giftwish.common.exception.BadRequestException;
import com.giftwish.common.exception.ForbiddenException;
import com.giftwish.common.exception.ResourceNotFoundException;
import com.giftwish.gift.dto.*;
import com.giftwish.gift.entity.CashFund;
import com.giftwish.gift.entity.CashFund.FundStatus;
import com.giftwish.gift.entity.FundContribution;
import com.giftwish.gift.entity.FundContribution.PaymentStatus;
import com.giftwish.gift.repository.CashFundRepository;
import com.giftwish.gift.repository.FundContributionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing cash funds (Honeymoon Fund, Home Fund, etc.).
 * कैश फंड प्रबंधन के लिए सेवा
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CashFundService {
    
    private final CashFundRepository fundRepository;
    private final FundContributionRepository contributionRepository;
    private final FeeCalculatorService feeCalculator;
    
    /**
     * Create a new cash fund.
     * नया कैश फंड बनाएं
     */
    @Transactional
    public CashFundResponse createFund(UUID eventId, UUID hostId, CashFundRequest request) {
        log.info("Creating cash fund for event: {}", eventId);
        
        CashFund fund = CashFund.builder()
                .eventId(eventId)
                .hostId(hostId)
                .name(request.getName())
                .nameHindi(request.getNameHindi())
                .description(request.getDescription())
                .descriptionHindi(request.getDescriptionHindi())
                .fundType(request.getFundType())
                .coverImageUrl(request.getCoverImageUrl())
                .targetAmount(request.getTargetAmount())
                .minimumContribution(request.getMinimumContribution())
                .allowOverfunding(request.isAllowOverfunding())
                .showProgress(request.isShowProgress())
                .showContributors(request.isShowContributors())
                .showAmounts(request.isShowAmounts())
                .allowAnonymous(request.isAllowAnonymous())
                .status(FundStatus.ACTIVE)
                .build();
        
        fund = fundRepository.save(fund);
        log.info("Cash fund created: {} - {}", fund.getId(), fund.getName());
        
        return CashFundResponse.fromEntity(fund);
    }
    
    /**
     * Get fund by ID.
     * ID द्वारा फंड प्राप्त करें
     */
    @Transactional(readOnly = true)
    public CashFundResponse getFundById(UUID fundId) {
        CashFund fund = findFundOrThrow(fundId);
        return CashFundResponse.fromEntity(fund);
    }
    
    /**
     * Get all funds for an event.
     * इवेंट के सभी फंड प्राप्त करें
     */
    @Transactional(readOnly = true)
    public List<CashFundResponse> getFundsByEventId(UUID eventId) {
        List<CashFund> funds = fundRepository.findByEventIdOrderByCreatedAtDesc(eventId);
        return funds.stream()
                .map(CashFundResponse::fromEntity)
                .toList();
    }
    
    /**
     * Get active funds for an event (for guests).
     * इवेंट के सक्रिय फंड प्राप्त करें
     */
    @Transactional(readOnly = true)
    public List<CashFundResponse> getActiveFunds(UUID eventId) {
        List<CashFund> funds = fundRepository.findActiveFundsByEventId(eventId);
        return funds.stream()
                .map(CashFundResponse::fromEntity)
                .toList();
    }
    
    /**
     * Update a cash fund.
     * कैश फंड अपडेट करें
     */
    @Transactional
    public CashFundResponse updateFund(UUID fundId, UUID userId, CashFundRequest request) {
        CashFund fund = findFundOrThrow(fundId);
        validateHostAccess(fund, userId);
        
        if (request.getName() != null) fund.setName(request.getName());
        if (request.getNameHindi() != null) fund.setNameHindi(request.getNameHindi());
        if (request.getDescription() != null) fund.setDescription(request.getDescription());
        if (request.getDescriptionHindi() != null) fund.setDescriptionHindi(request.getDescriptionHindi());
        if (request.getFundType() != null) fund.setFundType(request.getFundType());
        if (request.getCoverImageUrl() != null) fund.setCoverImageUrl(request.getCoverImageUrl());
        if (request.getTargetAmount() != null) fund.setTargetAmount(request.getTargetAmount());
        if (request.getMinimumContribution() != null) fund.setMinimumContribution(request.getMinimumContribution());
        fund.setAllowOverfunding(request.isAllowOverfunding());
        fund.setShowProgress(request.isShowProgress());
        fund.setShowContributors(request.isShowContributors());
        fund.setShowAmounts(request.isShowAmounts());
        fund.setAllowAnonymous(request.isAllowAnonymous());
        
        fund = fundRepository.save(fund);
        log.info("Cash fund updated: {}", fundId);
        
        return CashFundResponse.fromEntity(fund);
    }
    
    /**
     * Pause a fund.
     * फंड रोकें
     */
    @Transactional
    public CashFundResponse pauseFund(UUID fundId, UUID userId) {
        CashFund fund = findFundOrThrow(fundId);
        validateHostAccess(fund, userId);
        
        if (fund.getStatus() != FundStatus.ACTIVE) {
            throw new BadRequestException(
                    "Only active funds can be paused",
                    "केवल सक्रिय फंड को रोका जा सकता है"
            );
        }
        
        fund.setStatus(FundStatus.PAUSED);
        fund = fundRepository.save(fund);
        
        return CashFundResponse.fromEntity(fund);
    }
    
    /**
     * Resume a paused fund.
     * रुके हुए फंड को फिर से शुरू करें
     */
    @Transactional
    public CashFundResponse resumeFund(UUID fundId, UUID userId) {
        CashFund fund = findFundOrThrow(fundId);
        validateHostAccess(fund, userId);
        
        if (fund.getStatus() != FundStatus.PAUSED) {
            throw new BadRequestException(
                    "Only paused funds can be resumed",
                    "केवल रुके हुए फंड को फिर से शुरू किया जा सकता है"
            );
        }
        
        fund.setStatus(FundStatus.ACTIVE);
        fund = fundRepository.save(fund);
        
        return CashFundResponse.fromEntity(fund);
    }
    
    /**
     * Delete (cancel) a fund.
     * फंड हटाएं
     */
    @Transactional
    public void deleteFund(UUID fundId, UUID userId) {
        CashFund fund = findFundOrThrow(fundId);
        validateHostAccess(fund, userId);
        
        if (fund.getCurrentAmount().compareTo(BigDecimal.ZERO) > 0) {
            throw new BadRequestException(
                    "Cannot delete fund with existing contributions. Please initiate refunds first.",
                    "मौजूदा योगदान वाले फंड को हटाया नहीं जा सकता। कृपया पहले रिफंड शुरू करें।"
            );
        }
        
        fund.setStatus(FundStatus.CANCELLED);
        fundRepository.save(fund);
        
        log.info("Cash fund cancelled: {}", fundId);
    }
    
    /**
     * Contribute to a fund.
     * फंड में योगदान करें
     */
    @Transactional
    public ContributionResponse contribute(UUID fundId, UUID guestId, ContributionRequest request) {
        CashFund fund = findFundOrThrow(fundId);
        
        // Validations
        if (!fund.canAcceptContribution()) {
            throw new BadRequestException(
                    "This fund is not accepting contributions",
                    "यह फंड योगदान स्वीकार नहीं कर रहा है"
            );
        }
        
        if (request.getAmount().compareTo(fund.getMinimumContribution()) < 0) {
            throw new BadRequestException(
                    "Minimum contribution is ₹" + fund.getMinimumContribution(),
                    "न्यूनतम योगदान ₹" + fund.getMinimumContribution() + " है"
            );
        }
        
        // Calculate fees
        FeeCalculatorService.FeeBreakdown fees = feeCalculator.calculateFees(request.getAmount());
        
        // Create contribution (payment pending)
        FundContribution contribution = FundContribution.builder()
                .fund(fund)
                .guestId(guestId)
                .guestName(request.getGuestName())
                .guestEmail(request.getGuestEmail())
                .guestPhone(request.getGuestPhone())
                .amount(request.getAmount())
                .message(request.getMessage())
                .messageHindi(request.getMessageHindi())
                .isAnonymous(request.isAnonymous())
                .paymentStatus(PaymentStatus.PENDING)
                .platformFee(fees.getPlatformFee())
                .gatewayFee(fees.getGatewayFee())
                .gstAmount(fees.getGstAmount())
                .totalPaid(fees.getTotalAmount())
                .build();
        
        contribution = contributionRepository.save(contribution);
        log.info("Contribution created: {} - ₹{} for fund: {}", contribution.getId(), request.getAmount(), fundId);
        
        return ContributionResponse.fromEntity(contribution);
    }
    
    /**
     * Get contributions for a fund.
     * फंड के योगदान प्राप्त करें
     */
    @Transactional(readOnly = true)
    public PagedResponse<ContributionResponse> getContributions(UUID fundId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<FundContribution> contributions = contributionRepository.findByFundIdOrderByContributedAtDesc(fundId, pageable);
        
        List<ContributionResponse> content = contributions.getContent().stream()
                .map(ContributionResponse::fromEntity)
                .toList();
        
        return PagedResponse.of(content, page, size, contributions.getTotalElements());
    }
    
    /**
     * Get recent contributions (public - for display).
     * हाल के योगदान प्राप्त करें
     */
    @Transactional(readOnly = true)
    public List<ContributionResponse> getRecentContributions(UUID fundId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<FundContribution> contributions = contributionRepository.findRecentContributions(fundId, pageable);
        
        return contributions.stream()
                .map(ContributionResponse::fromEntity)
                .toList();
    }
    
    /**
     * Handle successful payment callback.
     * सफल भुगतान कॉलबैक को संभालें
     */
    @Transactional
    public void handlePaymentSuccess(UUID contributionId, String razorpayPaymentId, String paymentMethod) {
        FundContribution contribution = contributionRepository.findById(contributionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Contribution not found",
                        "योगदान नहीं मिला"
                ));
        
        contribution.setPaymentStatus(PaymentStatus.COMPLETED);
        contribution.setRazorpayPaymentId(razorpayPaymentId);
        contribution.setPaymentMethod(paymentMethod);
        contribution.setPaymentCompletedAt(LocalDateTime.now());
        contributionRepository.save(contribution);
        
        // Update fund amount
        CashFund fund = contribution.getFund();
        fund.addContribution(contribution.getAmount());
        fundRepository.save(fund);
        
        log.info("Payment successful for contribution: {} - ₹{}", contributionId, contribution.getAmount());
        
        // TODO: Publish Kafka event for notifications
    }
    
    /**
     * Handle failed payment.
     * विफल भुगतान को संभालें
     */
    @Transactional
    public void handlePaymentFailure(UUID contributionId, String errorCode, String errorMessage) {
        FundContribution contribution = contributionRepository.findById(contributionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Contribution not found",
                        "योगदान नहीं मिला"
                ));
        
        contribution.setPaymentStatus(PaymentStatus.FAILED);
        contributionRepository.save(contribution);
        
        log.warn("Payment failed for contribution: {} - {}: {}", contributionId, errorCode, errorMessage);
    }
    
    /**
     * Get fund statistics.
     * फंड आंकड़े प्राप्त करें
     */
    @Transactional(readOnly = true)
    public FundStats getFundStats(UUID eventId) {
        BigDecimal totalCollected = fundRepository.getTotalCollectedByEventId(eventId);
        BigDecimal totalTarget = fundRepository.getTotalTargetByEventId(eventId);
        long fundCount = fundRepository.countByEventId(eventId);
        long activeFundCount = fundRepository.countByEventIdAndStatus(eventId, FundStatus.ACTIVE);
        
        return FundStats.builder()
                .totalFunds((int) fundCount)
                .activeFunds((int) activeFundCount)
                .totalCollected(totalCollected != null ? totalCollected : BigDecimal.ZERO)
                .totalTarget(totalTarget != null ? totalTarget : BigDecimal.ZERO)
                .build();
    }
    
    // ===== Helper Methods =====
    
    private CashFund findFundOrThrow(UUID fundId) {
        return fundRepository.findById(fundId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cash fund not found: " + fundId,
                        "कैश फंड नहीं मिला: " + fundId
                ));
    }
    
    private void validateHostAccess(CashFund fund, UUID userId) {
        if (!fund.getHostId().equals(userId)) {
            throw new ForbiddenException(
                    "You don't have permission to manage this fund",
                    "आपको इस फंड को प्रबंधित करने की अनुमति नहीं है"
            );
        }
    }
    
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class FundStats {
        private int totalFunds;
        private int activeFunds;
        private BigDecimal totalCollected;
        private BigDecimal totalTarget;
    }
}
