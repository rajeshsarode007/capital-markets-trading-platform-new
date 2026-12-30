package com.rajesh.capitalmarkets.portfolio;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreatePortfolioRequest(

        @NotNull(message = "Customer ID is required")
        @Positive(message = "Customer ID must be positive")
        Long customerId,

        @NotNull(message = "Stock symbol is required")
        @Size(max = 20, message = "Stock symbol cannot exceed 20 characters")
        @Pattern(
                regexp = "^[A-Z0-9.-]+$",
                message = "Stock symbol must contain uppercase letters, numbers, dots or hyphens"
        )
        String symbol,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Integer quantity,

        @NotNull(message = "Average purchase price is required")
        @DecimalMin(
                value = "0.0",
                inclusive = false,
                message = "Average purchase price must be greater than zero"
        )
        BigDecimal averagePurchasePrice
) {
}
