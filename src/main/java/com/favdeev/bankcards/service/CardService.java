package com.favdeev.bankcards.service;

import com.favdeev.bankcards.dto.BalanceResponse;
import com.favdeev.bankcards.dto.CardResponse;
import com.favdeev.bankcards.dto.CreateCardRequest;
import com.favdeev.bankcards.dto.PageResponse;
import com.favdeev.bankcards.entity.Card;
import com.favdeev.bankcards.entity.CardStatus;
import com.favdeev.bankcards.entity.User;
import com.favdeev.bankcards.repository.CardRepository;
import com.favdeev.bankcards.repository.UserRepository;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CryptoService cryptoService;

    public CardResponse createCard(CreateCardRequest request) {
        User owner = userRepository.findById(request.ownerId())
                .orElseThrow(() -> new IllegalArgumentException("Owner not found"));

        String cardNumber = normalizeCardNumber(request.cardNumber());
        String last4 = cardNumber.substring(cardNumber.length() - 4);
        CardStatus status = YearMonth.now().isAfter(YearMonth.of(request.expiryYear(), request.expiryMonth()))
                ? CardStatus.EXPIRED
                : CardStatus.ACTIVE;

        Card card = Card.builder()
                .ownerId(owner.getId())
                .encryptedNumber(cryptoService.encrypt(cardNumber))
                .last4(last4)
                .expiryMonth(request.expiryMonth())
                .expiryYear(request.expiryYear())
                .status(status)
                .balance(request.balance())
                .build();

        return toResponse(cardRepository.save(card));
    }

    public PageResponse<CardResponse> listOwnCards(UUID ownerId, String query, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Card> cards = (query == null || query.isBlank())
                ? cardRepository.findByOwnerId(ownerId, pageable)
                : cardRepository.findByOwnerIdAndLast4ContainingIgnoreCase(ownerId, query.trim(), pageable);
        return new PageResponse<>(
                cards.stream().map(this::toResponse).toList(),
                page,
                size,
                cards.getTotalElements());
    }

    public PageResponse<CardResponse> listAllCards(String query, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Card> cards = cardRepository.findAll(pageable);
        List<CardResponse> filtered = cards.stream()
                .filter(card -> query == null || query.isBlank() || card.getLast4().contains(query.trim()))
                .map(this::toResponse)
                .toList();
        return new PageResponse<>(filtered, page, size, cards.getTotalElements());
    }

    public CardResponse getOwnCard(UUID cardId, UUID ownerId) {
        Card card = cardRepository.findByIdAndOwnerId(cardId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        return toResponse(card);
    }

    @Transactional
    public CardResponse blockOwnCard(UUID cardId, UUID ownerId) {
        Card card = cardRepository.findByIdAndOwnerId(cardId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        card.setStatus(CardStatus.BLOCKED);
        return toResponse(cardRepository.save(card));
    }

    @Transactional
    public CardResponse adminBlockCard(UUID cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        card.setStatus(CardStatus.BLOCKED);
        return toResponse(cardRepository.save(card));
    }

    @Transactional
    public CardResponse adminActivateCard(UUID cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        card.setStatus(CardStatus.ACTIVE);
        return toResponse(cardRepository.save(card));
    }

    @Transactional
    public void adminDeleteCard(UUID cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new IllegalArgumentException("Card not found");
        }
        cardRepository.deleteById(cardId);
    }

    public BalanceResponse getBalance(UUID cardId, UUID ownerId) {
        Card card = cardRepository.findByIdAndOwnerId(cardId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
        return new BalanceResponse(card.getId(), card.getBalance());
    }

    public Card getCardForOwner(UUID cardId, UUID ownerId) {
        return cardRepository.findByIdAndOwnerId(cardId, ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
    }

    public Card getCard(UUID cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
    }

    public CardResponse toResponse(Card card) {
        return new CardResponse(
                card.getId(),
                card.getOwnerId(),
                mask(card.getLast4()),
                card.getLast4(),
                String.format("%02d/%d", card.getExpiryMonth(), card.getExpiryYear()),
                card.getStatus(),
                card.getBalance()
        );
    }

    private String normalizeCardNumber(String cardNumber) {
        String normalized = cardNumber.replaceAll("\\s+", "");
        if (!normalized.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must contain 16 digits");
        }
        return normalized;
    }

    private String mask(String last4) {
        return "**** **** **** " + last4;
    }
}
