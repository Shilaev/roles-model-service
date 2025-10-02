package com.smk.rolesmodelservice.dto.roles_model.User;

import com.smk.rolesmodelservice.dto.roles_model.Namespace.NamespaceWithContentDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.ZonedDateTime;
import java.util.List;

public record CreateUserDto(
        @NotBlank String username,
        String password,

        @NotNull Boolean isEnabled,
        String disabledReason,
        ZonedDateTime disabledAt,

        @NotNull Boolean isBlocked,
        String blockedReason,
        ZonedDateTime blockedAt,

        List<NamespaceWithContentDto> namespaceWithContent,
        Boolean useNodePrivileges
) {
}
