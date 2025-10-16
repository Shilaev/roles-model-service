package com.smk.rolesmodelservice.dto.roles_model.User;

import java.time.ZonedDateTime;
import java.util.UUID;

public record ReadUserOnlyDto(
        UUID id,
        String username,
        String password,

        Boolean isEnabled,
        String disabledReason,
        ZonedDateTime disabledAt,

        Boolean isBlocked,
        String blockedReason,
        ZonedDateTime blockedAt,

        Boolean useNodePrivileges
) {
}
