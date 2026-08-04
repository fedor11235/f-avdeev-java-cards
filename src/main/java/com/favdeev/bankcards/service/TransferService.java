package com.favdeev.bankcards.service;

import com.favdeev.bankcards.dto.TransferRequest;
import com.favdeev.bankcards.entity.Card;
import com.favdeev.bankcards.entity.CardStatus;
import com.favdeev.bankcards.entity.Transfer;
import com.favdeev.bankcards.repository.CardRepository;
import com.favdeev.bankcards.repository.TransferRepository;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final CardRepository cardRepository;
    private final TransferRepository transferRepository;

    @Transactional
    public Transfer transferBetweenOwnCards(UUID ownerId, TransferRequest request) {
        if (request.fromCardId().equals(request.toCardId())) {
            throw new IllegalArgumentException("Cards must be different");
        }

        Card fromCard = cardRepository.findByIdAndOwnerId(request.fromCardId(), ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Source card not found"));
        Card toCard = cardRepository.findByIdAndOwnerId(request.toCardId(), ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Target card not found"));

        if (fromCard.getStatus() != CardStatus.ACTIVE || toCard.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalArgumentException("Cards must be active");
        }

        BigDecimal amount = request.amount();
        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));
        cardRepository.save(fromCard);
        cardRepository.save(toCard);

        Transfer transfer = Transfer.builder()
                .fromCardId(fromCard.getId())
                .toCardId(toCard.getId())
                .amount(amount)
                .build();
        return transferRepository.save(transfer);
    }
}
