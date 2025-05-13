package com.smk.rolesmodelservice.dto.namespace;

import jakarta.validation.constraints.NotBlank;

public record CreateNamespaceDto(
        @NotBlank String title,
        String description
) {
}
