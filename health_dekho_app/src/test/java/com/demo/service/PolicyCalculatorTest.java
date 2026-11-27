package com.demo.service;

import com.demo.entity.PremiumFrequency;
import com.demo.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PolicyCalculatorTest {

    @Test
    void maturityDateMatchesPdfSampleData() {
        assertEquals(LocalDate.of(2046, 11, 19), PolicyCalculator.maturityDate(LocalDate.of(2026, 11, 20), 240));
        assertEquals(LocalDate.of(2027, 11, 19), PolicyCalculator.maturityDate(LocalDate.of(2026, 11, 20), 12));
    }

    @Test
    void installmentCountAndTotalMatchPdfSampleData() {
        int monthly = PolicyCalculator.installmentCount(240, PremiumFrequency.MONTHLY);
        assertEquals(240, monthly);
        assertEquals(new BigDecimal("300000.00"), PolicyCalculator.totalPremium(new BigDecimal("1250.00"), monthly));

        assertEquals(1, PolicyCalculator.installmentCount(12, PremiumFrequency.YEARLY));
        assertEquals(40, PolicyCalculator.installmentCount(120, PremiumFrequency.QUARTERLY));
        assertEquals(2, PolicyCalculator.installmentCount(12, PremiumFrequency.HALF_YEARLY));
    }

    @Test
    void termThatIsNotAMultipleOfFrequencyIsRejected() {
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> PolicyCalculator.installmentCount(10, PremiumFrequency.QUARTERLY));
        assertEquals(422, ex.getStatus().value());
    }

    @Test
    void scheduleHasSequentialNumbersDueDatesAndOneMonthGrace() {
        List<PolicyCalculator.InstallmentPlan> plan = PolicyCalculator.schedule(
                LocalDate.of(2026, 11, 20), 12, PremiumFrequency.QUARTERLY, new BigDecimal("7500"));

        assertEquals(4, plan.size());
        assertEquals(1, plan.get(0).number());
        assertEquals(LocalDate.of(2026, 11, 20), plan.get(0).dueDate());
        assertEquals(LocalDate.of(2026, 12, 20), plan.get(0).gracePeriodEndDate());
        assertEquals(LocalDate.of(2027, 2, 20), plan.get(1).dueDate());
        assertEquals(LocalDate.of(2027, 8, 20), plan.get(3).dueDate());
        assertEquals(new BigDecimal("7500.00"), plan.get(3).amount());
    }

    @Test
    void scheduleDoesNotDriftWhenStartDayIsEndOfMonth() {
        List<PolicyCalculator.InstallmentPlan> plan = PolicyCalculator.schedule(
                LocalDate.of(2027, 1, 31), 3, PremiumFrequency.MONTHLY, new BigDecimal("100"));

        assertEquals(LocalDate.of(2027, 1, 31), plan.get(0).dueDate());
        assertEquals(LocalDate.of(2027, 2, 28), plan.get(1).dueDate());
        assertEquals(LocalDate.of(2027, 3, 31), plan.get(2).dueDate());
    }

    @Test
    void ageIsCalculatedInCompletedYears() {
        assertEquals(36, PolicyCalculator.ageOn(LocalDate.of(1990, 4, 15), LocalDate.of(2026, 11, 20)));
        assertEquals(35, PolicyCalculator.ageOn(LocalDate.of(1990, 12, 1), LocalDate.of(2026, 11, 20)));
    }
}
