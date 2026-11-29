package com.demo.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * @param startDate optional; defaults to today and may not be in the past
 */
public record PolicyRegistrationRequest(
        @NotNull(message = "Product is required") Long productId,
        LocalDate startDate) {
}
