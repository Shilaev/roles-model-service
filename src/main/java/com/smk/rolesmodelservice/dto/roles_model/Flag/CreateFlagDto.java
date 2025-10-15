package com.smk.rolesmodelservice.dto.roles_model.Flag;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record CreateFlagDto(
        @NotBlank String title,
        UUID namespaceId
) {
}
