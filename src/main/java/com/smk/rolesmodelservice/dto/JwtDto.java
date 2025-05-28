package com.smk.rolesmodelservice.dto;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public record JwtDto(
        UUID userId,
        String username,
        List<String> privileges,

        String serviceName,

        ZonedDateTime createdAt,
        ZonedDateTime expiresAt
) {
}
