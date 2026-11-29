package com.demo.dto;

import com.demo.entity.PremiumFrequency;

import java.math.BigDecimal;

public record RecommendationItemResponse(
        Long recommendationId,
        Integer rank,
        Long productId,
        String productCode,
        String policyName,
        String policyType,
        Integer termMonths,
        BigDecimal sumInsured,
        PremiumFrequency premiumFrequency,
        BigDecimal premiumAmount,
        String recommendationReason,
        String suitability) {
}
