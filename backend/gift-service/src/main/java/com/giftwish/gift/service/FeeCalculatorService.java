package com.giftwish.gift.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service for calculating platform and gateway fees.
 * प्लेटफॉर्म और गेटवे शुल्क गणना के लिए सेवा
 * 
 * Fee Structure:
 * - Platform Fee: 2.5% of base amount
 * - Gateway Fee: 2% of base amount (Razorpay)
 * - GST: 18% on (Platform Fee + Gateway Fee)
 * 
 * Example for ₹1000 contribution:
 * - Platform Fee: ₹25
 * - Gateway Fee: ₹20
 * - GST (18% of ₹45): ₹8.10
 * - Total: ₹1000 + ₹25 + ₹20 + ₹8.10 = ₹1053.10
 */
@Service
public class FeeCalculatorService {
    
    @Value("${giftwish.fees.platform-rate:0.025}")
    private BigDecimal platformFeeRate;  // 2.5%
    
    @Value("${giftwish.fees.gateway-rate:0.02}")
    private BigDecimal gatewayFeeRate;  // 2%
    
    @Value("${giftwish.fees.gst-rate:0.18}")
    private BigDecimal gstRate;  // 18%
    
    /**
     * Calculate fee breakdown for a given amount.
     * दी गई राशि के लिए शुल्क विवरण की गणना करें
     */
    public FeeBreakdown calculateFees(BigDecimal baseAmount) {
        // Platform fee: 2.5% of base amount
        BigDecimal platformFee = baseAmount.multiply(platformFeeRate)
                .setScale(2, RoundingMode.HALF_UP);
        
        // Gateway fee: 2% of base amount
        BigDecimal gatewayFee = baseAmount.multiply(gatewayFeeRate)
                .setScale(2, RoundingMode.HALF_UP);
        
        // GST: 18% on fees
        BigDecimal totalFees = platformFee.add(gatewayFee);
        BigDecimal gstAmount = totalFees.multiply(gstRate)
                .setScale(2, RoundingMode.HALF_UP);
        
        // Total amount to charge
        BigDecimal totalAmount = baseAmount.add(platformFee).add(gatewayFee).add(gstAmount);
        
        return FeeBreakdown.builder()
                .baseAmount(baseAmount)
                .platformFee(platformFee)
                .gatewayFee(gatewayFee)
                .gstAmount(gstAmount)
                .totalFees(totalFees.add(gstAmount))
                .totalAmount(totalAmount)
                .platformFeePercentage(platformFeeRate.multiply(BigDecimal.valueOf(100)))
                .gatewayFeePercentage(gatewayFeeRate.multiply(BigDecimal.valueOf(100)))
                .gstPercentage(gstRate.multiply(BigDecimal.valueOf(100)))
                .build();
    }
    
    /**
     * Get a displayable fee summary for guests.
     * अतिथियों के लिए प्रदर्शन योग्य शुल्क सारांश प्राप्त करें
     */
    public String getFeeSummary(BigDecimal baseAmount) {
        FeeBreakdown fees = calculateFees(baseAmount);
        
        return String.format(
                "Contribution: ₹%,.2f\n" +
                "Platform Fee (2.5%%): ₹%,.2f\n" +
                "Payment Gateway Fee (2%%): ₹%,.2f\n" +
                "GST (18%% on fees): ₹%,.2f\n" +
                "Total: ₹%,.2f",
                fees.getBaseAmount(),
                fees.getPlatformFee(),
                fees.getGatewayFee(),
                fees.getGstAmount(),
                fees.getTotalAmount()
        );
    }
    
    /**
     * Get fee summary in Hindi.
     * हिंदी में शुल्क सारांश प्राप्त करें
     */
    public String getFeeSummaryHindi(BigDecimal baseAmount) {
        FeeBreakdown fees = calculateFees(baseAmount);
        
        return String.format(
                "योगदान: ₹%,.2f\n" +
                "प्लेटफॉर्म शुल्क (2.5%%): ₹%,.2f\n" +
                "पेमेंट गेटवे शुल्क (2%%): ₹%,.2f\n" +
                "GST (शुल्क पर 18%%): ₹%,.2f\n" +
                "कुल: ₹%,.2f",
                fees.getBaseAmount(),
                fees.getPlatformFee(),
                fees.getGatewayFee(),
                fees.getGstAmount(),
                fees.getTotalAmount()
        );
    }
    
    /**
     * Calculate net amount host receives after all fees.
     * सभी शुल्कों के बाद होस्ट को मिलने वाली शुद्ध राशि की गणना करें
     */
    public BigDecimal calculateNetToHost(BigDecimal totalContributions) {
        // Host receives the base amount (contribution without fees)
        // Since guests pay the fees, host gets the full contribution amount
        return totalContributions;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FeeBreakdown {
        private BigDecimal baseAmount;
        private BigDecimal platformFee;
        private BigDecimal gatewayFee;
        private BigDecimal gstAmount;
        private BigDecimal totalFees;
        private BigDecimal totalAmount;
        private BigDecimal platformFeePercentage;
        private BigDecimal gatewayFeePercentage;
        private BigDecimal gstPercentage;
        
        public String getFormattedPlatformFee() {
            return "₹" + String.format("%,.2f", platformFee);
        }
        
        public String getFormattedGatewayFee() {
            return "₹" + String.format("%,.2f", gatewayFee);
        }
        
        public String getFormattedGstAmount() {
            return "₹" + String.format("%,.2f", gstAmount);
        }
        
        public String getFormattedTotalFees() {
            return "₹" + String.format("%,.2f", totalFees);
        }
        
        public String getFormattedTotalAmount() {
            return "₹" + String.format("%,.2f", totalAmount);
        }
    }
}
