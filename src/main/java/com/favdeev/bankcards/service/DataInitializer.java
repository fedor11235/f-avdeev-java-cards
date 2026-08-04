package com.favdeev.bankcards.service;

import com.favdeev.bankcards.entity.Card;
import com.favdeev.bankcards.entity.CardStatus;
import com.favdeev.bankcards.entity.Role;
import com.favdeev.bankcards.entity.User;
import com.favdeev.bankcards.repository.CardRepository;
import com.favdeev.bankcards.repository.UserRepository;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CardRepository cardRepository;
    private final PasswordEncoder passwordEncoder;
    private final CryptoService cryptoService;

    @Override
    public void run(String... args) {
        User admin = userRepository.findByEmail("admin@demo.local").orElseGet(() -> userRepository.save(
                User.builder()
                        .firstName("Admin")
                        .lastName("User")
                        .email("admin@demo.local")
                        .passwordHash(passwordEncoder.encode("Admin123!"))
                        .role(Role.ADMIN)
                        .enabled(true)
                        .build()));

        User user = userRepository.findByEmail("user@demo.local").orElseGet(() -> userRepository.save(
                User.builder()
                        .firstName("Demo")
                        .lastName("User")
                        .email("user@demo.local")
                        .passwordHash(passwordEncoder.encode("User12345"))
                        .role(Role.USER)
                        .enabled(true)
                        .build()));

        if (cardRepository.findByOwnerId(user.getId()).isEmpty()) {
            cardRepository.save(Card.builder()
                    .ownerId(user.getId())
                    .encryptedNumber(cryptoService.encrypt("4111111111111111"))
                    .last4("1111")
                    .expiryMonth(12)
                    .expiryYear(2030)
                    .status(CardStatus.ACTIVE)
                    .balance(new BigDecimal("15000.00"))
                    .build());
            cardRepository.save(Card.builder()
                    .ownerId(user.getId())
                    .encryptedNumber(cryptoService.encrypt("5500000000000004"))
                    .last4("0004")
                    .expiryMonth(11)
                    .expiryYear(2031)
                    .status(CardStatus.ACTIVE)
                    .balance(new BigDecimal("5000.00"))
                    .build());
        }
    }
}
