package com.smk.rolesmodelservice.dto.roles_model.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record CreateUserDto(
        @NotBlank String username,
        @NotBlank String password,

        @NotNull Boolean isEnabled,
        String disabledReason,
        ZonedDateTime disabledAt,

        @NotNull Boolean isBlocked,
        String blockedReason,
        ZonedDateTime blockedAt,

        Map<UUID, Boolean> userFlags,
        List<UUID> situationData,
        List<UUID> libraryData,
        List<@NotNull UUID> namespaces,
        List<UUID> privileges,
        List<UUID> nodes
) {
}
