package com.smk.rolesmodelservice.dto.Jwt;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public record JwtDto(
        UUID userId,
        String username,
        List<UUID> privileges,

        String namespaceName,

        ZonedDateTime createdAt,
        ZonedDateTime expiresAt
) {
}
