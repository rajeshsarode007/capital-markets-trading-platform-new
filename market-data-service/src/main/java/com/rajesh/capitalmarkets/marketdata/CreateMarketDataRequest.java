package com.rajesh.capitalmarkets.marketdata;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateMarketDataRequest(

    @NotBlank(message = "Stock symbol is required")
    @Size(max = 20, message = "Symbol must not exceed 20 characters")
    @Pattern(
        regexp = "^[A-Z0-9.-]+$",
        message = "Symbol must contain uppercase letters, numbers, dots or hyphens"
    )
    String symbol,

    @NotBlank(message = "Company name is required")
    @Size(max = 100, message = "Company name must not exceed 100 characters")
    String companyName,

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false,
        message = "Price must be greater than zero")
    BigDecimal price,

    @NotBlank(message = "Currency is required")
    @Pattern(regexp = "^[A-Z]{3}$",
        message = "Currency must be a three-letter uppercase code")
    String currency,

    @NotBlank(message = "Exchange is required")
    @Size(max = 20, message = "Exchange must not exceed 20 characters")
    String exchange

) {
}
