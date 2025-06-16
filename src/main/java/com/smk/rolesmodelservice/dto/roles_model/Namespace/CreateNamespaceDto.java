package com.smk.rolesmodelservice.dto.roles_model.Namespace;

import jakarta.validation.constraints.NotBlank;

public record CreateNamespaceDto(
        @NotBlank String title,
        String description
) {
}
