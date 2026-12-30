package com.rajesh.capitalmarkets.settlement;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateSettlementRequest(

        @NotNull(message = "Trade ID is required")
        @Positive(message = "Trade ID must be positive")
        Long tradeId,

        @NotNull(message = "Customer ID is required")
        @Positive(message = "Customer ID must be positive")
        Long customerId,

        @NotBlank(message = "Stock symbol is required")
        @Pattern(regexp = "^[A-Z0-9.-]+$", message = "Symbol must contain uppercase letters, numbers, dots or hyphens")
        String symbol,

        @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.0001", message = "Quantity must be greater than zero")
        BigDecimal quantity,

        @NotNull(message = "Settlement amount is required")
        @DecimalMin(value = "0.0001", message = "Settlement amount must be greater than zero")
        BigDecimal settlementAmount,

        @NotBlank(message = "Settlement type is required")
        @Pattern(regexp = "BUY|SELL", message = "Settlement type must be BUY or SELL")
        String settlementType
) {
}
