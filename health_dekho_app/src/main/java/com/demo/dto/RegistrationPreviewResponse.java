package com.demo.dto;

import com.demo.entity.PremiumFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Pre-populated, server-calculated values for the policy registration form. */
public record RegistrationPreviewResponse(
        String customerName,
        LocalDate dateOfBirth,
        String email,
        String phone,
        Long productId,
        String productCode,
        String policyType,
        String policyName,
        Integer termMonths,
        LocalDate startDate,
        LocalDate maturityDate,
        PremiumFrequency premiumFrequency,
        BigDecimal premiumAmount,
        BigDecimal sumInsured,
        Integer installmentCount,
        BigDecimal totalPremiumPayable) {
}
