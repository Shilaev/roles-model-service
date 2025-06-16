package com.smk.rolesmodelservice.dto.roles_model.Namespace;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ReadNamespaceDto(
        @NotNull UUID id,
        @NotBlank String title,
        String description
) {
}
