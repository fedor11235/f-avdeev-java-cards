package com.favdeev.bankcards.repository;

import com.favdeev.bankcards.entity.Transfer;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, UUID> {
}
