package com.smk.rolesmodelservice.dto.user;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

public record ReadUserDto(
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
