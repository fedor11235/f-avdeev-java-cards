package com.favdeev.bankcards.controller;

import com.favdeev.bankcards.dto.BalanceResponse;
import com.favdeev.bankcards.dto.CardResponse;
import com.favdeev.bankcards.dto.PageResponse;
import com.favdeev.bankcards.entity.Role;
import com.favdeev.bankcards.security.UserPrincipal;
import com.favdeev.bankcards.service.CardService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @GetMapping
    public PageResponse<CardResponse> listOwn(
            Authentication authentication,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        return cardService.listOwnCards(principal.getId(), q, page, size);
    }

    @GetMapping("/{cardId}")
    public CardResponse getOwnCard(Authentication authentication, @PathVariable UUID cardId) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        return cardService.getOwnCard(cardId, principal.getId());
    }

    @PostMapping("/{cardId}/block-request")
    public CardResponse block(Authentication authentication, @PathVariable UUID cardId) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        return cardService.blockOwnCard(cardId, principal.getId());
    }

    @GetMapping("/{cardId}/balance")
    public BalanceResponse balance(Authentication authentication, @PathVariable UUID cardId) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        return cardService.getBalance(cardId, principal.getId());
    }
}
