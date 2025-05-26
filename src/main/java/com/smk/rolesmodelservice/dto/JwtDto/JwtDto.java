package com.smk.rolesmodelservice.dto.JwtDto;

import java.time.ZonedDateTime;
import java.util.List;

public record JwtDto(
        String userId,
        String username,
        List<String> privileges,

        String serviceName,

        ZonedDateTime createdAt,
        ZonedDateTime expiresAt
) {
}
