package com.demo.service;

import com.demo.entity.PremiumFrequency;
import com.demo.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Deterministic policy date and financial calculations. All money uses BigDecimal; AI is never involved here.
 */
public final class PolicyCalculator {

    /** Grace period after an installment due date, in months. */
    static final int GRACE_PERIOD_MONTHS = 1;

    private PolicyCalculator() {
    }

    public record InstallmentPlan(int number, LocalDate dueDate, LocalDate gracePeriodEndDate, BigDecimal amount) {
    }

    /** Last day of coverage: start date plus the term, minus one day (e.g. 2026-11-20 + 240 months -> 2046-11-19). */
    public static LocalDate maturityDate(LocalDate startDate, int termMonths) {
        return startDate.plusMonths(termMonths).minusDays(1);
    }

    /** Number of installments; the term must be an exact multiple of the premium frequency interval. */
    public static int installmentCount(int termMonths, PremiumFrequency frequency) {
        if (termMonths <= 0) {
            throw BusinessRuleException.unprocessable("Policy term must be positive.");
        }
        if (termMonths % frequency.getMonths() != 0) {
            throw BusinessRuleException.unprocessable("Policy term of " + termMonths
                    + " months is not an exact multiple of the " + frequency + " premium frequency.");
        }
        return termMonths / frequency.getMonths();
    }

    public static BigDecimal totalPremium(BigDecimal premiumAmount, int installmentCount) {
        return premiumAmount.multiply(BigDecimal.valueOf(installmentCount)).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    /** Installment n is due start + (n-1) * interval months; its grace period ends one month after the due date. */
    public static List<InstallmentPlan> schedule(LocalDate startDate, int termMonths,
                                                 PremiumFrequency frequency, BigDecimal premiumAmount) {
        int count = installmentCount(termMonths, frequency);
        BigDecimal amount = premiumAmount.setScale(2, java.math.RoundingMode.HALF_UP);
        return IntStream.rangeClosed(1, count)
                .mapToObj(n -> {
                    LocalDate due = startDate.plusMonths((long) (n - 1) * frequency.getMonths());
                    return new InstallmentPlan(n, due, due.plusMonths(GRACE_PERIOD_MONTHS), amount);
                })
                .toList();
    }

    public static int ageOn(LocalDate dateOfBirth, LocalDate onDate) {
        return Period.between(dateOfBirth, onDate).getYears();
    }
}
