package com.smk.rolesmodelservice.dto.namespace;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UpdateNamespaceDto(
        @NotNull UUID id,
        String title,
        String description
) {
}
