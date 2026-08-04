package com.favdeev.bankcards.controller;

import com.favdeev.bankcards.dto.CardResponse;
import com.favdeev.bankcards.dto.CreateCardRequest;
import com.favdeev.bankcards.dto.PageResponse;
import com.favdeev.bankcards.dto.UpdateRoleRequest;
import com.favdeev.bankcards.dto.UserResponse;
import com.favdeev.bankcards.service.AdminService;
import com.favdeev.bankcards.service.CardService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final CardService cardService;
    private final AdminService adminService;

    @GetMapping("/cards")
    public PageResponse<CardResponse> cards(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return cardService.listAllCards(q, page, size);
    }

    @PostMapping("/cards")
    public CardResponse createCard(@Valid @RequestBody CreateCardRequest request) {
        return cardService.createCard(request);
    }

    @PatchMapping("/cards/{cardId}/block")
    public CardResponse blockCard(@PathVariable UUID cardId) {
        return cardService.adminBlockCard(cardId);
    }

    @PatchMapping("/cards/{cardId}/activate")
    public CardResponse activateCard(@PathVariable UUID cardId) {
        return cardService.adminActivateCard(cardId);
    }

    @DeleteMapping("/cards/{cardId}")
    public void deleteCard(@PathVariable UUID cardId) {
        cardService.adminDeleteCard(cardId);
    }

    @GetMapping("/users")
    public Page<UserResponse> users(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return adminService.listUsers(page, size);
    }

    @PatchMapping("/users/{userId}/role")
    public UserResponse updateRole(@PathVariable UUID userId, @Valid @RequestBody UpdateRoleRequest request) {
        return adminService.updateRole(userId, request);
    }

    @PatchMapping("/users/{userId}/disable")
    public UserResponse disableUser(@PathVariable UUID userId) {
        return adminService.setEnabled(userId, false);
    }
}
