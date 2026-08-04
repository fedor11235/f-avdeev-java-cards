package com.favdeev.bankcards.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateCardRequest(
        @NotNull UUID ownerId,
        @NotBlank String cardNumber,
        @Min(1) @Max(12) int expiryMonth,
        @Min(2026) int expiryYear,
        @NotNull @PositiveOrZero @DecimalMin(value = "0.00") BigDecimal balance
) {
}
