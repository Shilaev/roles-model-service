package com.smk.rolesmodelservice.dto.roles_model.User;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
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

        Map<UUID, Boolean> userFlags,
        List<UUID> situationData,
        List<UUID> libraryData,
        List<UUID> namespaces,
        List<UUID> privileges,
        List<UUID> nodes
) {
}
