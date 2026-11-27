package com.demo.dto;

import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** All inputs are optional; a missing date of birth falls back to the customer's profile. */
public record RecommendationRequest(
        @PastOrPresent(message = "Date of birth cannot be in the future") LocalDate dateOfBirth,
        @Size(max = 1000, message = "Insurance goals must be at most 1000 characters") String insuranceGoals,
        @Size(max = 100, message = "Preferred term must be at most 100 characters") String preferredTerm,
        @Size(max = 50, message = "Insurance type must be at most 50 characters") String insuranceType) {
}
