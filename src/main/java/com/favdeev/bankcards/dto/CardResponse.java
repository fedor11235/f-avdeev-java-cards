package com.favdeev.bankcards.dto;

import com.favdeev.bankcards.entity.CardStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record CardResponse(
        UUID id,
        UUID ownerId,
        String cardNumber,
        String last4,
        String expiry,
        CardStatus status,
        BigDecimal balance
) {
}
