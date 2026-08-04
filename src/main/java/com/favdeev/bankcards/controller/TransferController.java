package com.favdeev.bankcards.controller;

import com.favdeev.bankcards.dto.TransferRequest;
import com.favdeev.bankcards.entity.Transfer;
import com.favdeev.bankcards.security.UserPrincipal;
import com.favdeev.bankcards.service.TransferService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    public Transfer transfer(Authentication authentication, @Valid @RequestBody TransferRequest request) {
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        return transferService.transferBetweenOwnCards(principal.getId(), request);
    }
}
