package com.favdeev.bankcards.repository;

import com.favdeev.bankcards.entity.Card;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, UUID> {
    Page<Card> findByOwnerId(UUID ownerId, Pageable pageable);

    Page<Card> findByOwnerIdAndLast4ContainingIgnoreCase(UUID ownerId, String last4, Pageable pageable);

    Optional<Card> findByIdAndOwnerId(UUID id, UUID ownerId);

    List<Card> findByOwnerId(UUID ownerId);
}
