package com.demo.dto;

import com.demo.entity.PremiumFrequency;
import com.demo.entity.Suitability;

import java.math.BigDecimal;

public record RecommendationItemResponse(
        Long recommendationItemId,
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
        Suitability suitability) {
}
