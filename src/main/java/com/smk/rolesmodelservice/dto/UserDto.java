package com.smk.rolesmodelservice.dto;

import java.time.ZonedDateTime;
import java.util.UUID;

public record UserDto(
        UUID id,
        String username,
        String password,

        Boolean isEnabled,
        String disabledReason,
        ZonedDateTime disabledAt,

        Boolean isBlocked,
        String blockedReason,
        ZonedDateTime blockedAt,

        UUID userFlagId,
        UUID situationDataId,
        UUID libraryDataId,
        UUID namespaceId
) {
}
