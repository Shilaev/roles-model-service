package com.smk.rolesmodelservice.dto.roles_model.User;

import com.smk.rolesmodelservice.dto.roles_model.Namespace.LinkedEntities;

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

        Boolean useNodePrivileges,

        List<LinkedEntities> linkedEntities
) {
}
