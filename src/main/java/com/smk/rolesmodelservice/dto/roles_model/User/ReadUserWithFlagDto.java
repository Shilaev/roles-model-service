package com.smk.rolesmodelservice.dto.roles_model.User;

import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;

public record ReadUserWithFlagDto(
        UUID id,
        String username,
        String password,

        Boolean isEnabled,
        String disabledReason,
        ZonedDateTime disabledAt,

        Boolean isBlocked,
        String blockedReason,
        ZonedDateTime blockedAt,

        Boolean useNodePrivileges,

        Map<UUID, Boolean> userFlags
) {
}
