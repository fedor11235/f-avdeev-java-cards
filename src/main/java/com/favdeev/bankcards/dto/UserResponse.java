package com.favdeev.bankcards.dto;

import com.favdeev.bankcards.entity.Role;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String firstName,
        String lastName,
        String email,
        Role role,
        boolean enabled
) {
}
