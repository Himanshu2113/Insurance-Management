package com.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyRegistrationResponse(
        Long policyId,
        String policyNumber,
        String policyName,
        LocalDate startDate,
        LocalDate maturityDate,
        Integer installmentCount,
        BigDecimal totalPremiumPayable,
        String message) {
}
