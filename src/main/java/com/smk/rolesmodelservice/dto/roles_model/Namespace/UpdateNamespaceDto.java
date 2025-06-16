package com.smk.rolesmodelservice.dto.roles_model.Namespace;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UpdateNamespaceDto(
        @NotNull UUID id,
        String title,
        String description
) {
}
