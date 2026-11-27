package com.demo.entity;

public enum PremiumFrequency {
    MONTHLY(1), QUARTERLY(3), HALF_YEARLY(6), YEARLY(12);

    private final int months;

    PremiumFrequency(int months) {
        this.months = months;
    }

    /** Number of months between two consecutive installments. */
    public int getMonths() {
        return months;
    }
}
