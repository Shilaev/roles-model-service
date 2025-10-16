package com.smk.rolesmodelservice.dto.roles_model.User;

import jakarta.validation.constraints.NotNull;

import java.time.ZonedDateTime;
import java.util.UUID;

public record UpdateOnlyUserDto(
        UUID id,
        String username,
        String password,

        Boolean isEnabled,
        String disabledReason,
        ZonedDateTime disabledAt,

        @NotNull Boolean isBlocked,
        String blockedReason,
        ZonedDateTime blockedAt,

        Boolean useNodePrivileges
) {
}
