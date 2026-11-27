package com.demo.dto;

import com.demo.entity.InsuranceProduct;
import com.demo.entity.PremiumFrequency;

import java.math.BigDecimal;

public record ProductResponse(
        Long productId,
        String productCode,
        String policyName,
        String policyType,
        Integer termMonths,
        BigDecimal sumInsured,
        PremiumFrequency premiumFrequency,
        BigDecimal premiumAmount,
        Integer minEntryAge,
        Integer maxEntryAge) {

    public static ProductResponse from(InsuranceProduct p) {
        return new ProductResponse(p.getId(), p.getProductCode(), p.getPolicyName(), p.getPolicyType(),
                p.getTermMonths(), p.getSumInsured(), p.getPremiumFrequency(), p.getPremiumAmount(),
                p.getMinEntryAge(), p.getMaxEntryAge());
    }
}
