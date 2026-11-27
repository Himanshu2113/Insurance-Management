package com.demo.dto;

import com.demo.entity.CustomerPolicy;
import com.demo.entity.PolicyStatus;
import com.demo.entity.PremiumFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One row of the customer dashboard policy table. */
public record PolicySummaryResponse(
        Long policyId,
        String policyNumber,
        String policyName,
        String policyType,
        Integer termMonths,
        LocalDate startDate,
        LocalDate maturityDate,
        PremiumFrequency premiumFrequency,
        BigDecimal premiumAmount,
        BigDecimal sumInsured,
        PolicyStatus status) {

    public static PolicySummaryResponse from(CustomerPolicy p) {
        return new PolicySummaryResponse(p.getId(), p.getPolicyNumber(), p.getProduct().getPolicyName(),
                p.getProduct().getPolicyType(), p.getProduct().getTermMonths(), p.getStartDate(), p.getMaturityDate(),
                p.getPremiumFrequency(), p.getPremiumAmount(), p.getSumInsured(), p.getStatus());
    }
}
