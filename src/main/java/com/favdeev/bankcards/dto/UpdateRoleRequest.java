package com.favdeev.bankcards.dto;

import com.favdeev.bankcards.entity.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(
        @NotNull Role role
) {
}
