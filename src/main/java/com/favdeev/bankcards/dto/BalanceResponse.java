package com.favdeev.bankcards.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record BalanceResponse(
        UUID cardId,
        BigDecimal balance
) {
}
