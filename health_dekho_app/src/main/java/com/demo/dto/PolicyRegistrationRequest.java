package com.demo.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * @param startDate            optional; defaults to today and may not be in the past
 * @param recommendationItemId optional; set when registering from an AI recommendation
 */
public record PolicyRegistrationRequest(
        @NotNull(message = "Product is required") Long productId,
        LocalDate startDate,
        Long recommendationItemId) {
}
