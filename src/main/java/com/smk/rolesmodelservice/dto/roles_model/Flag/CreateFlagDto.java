package com.smk.rolesmodelservice.dto.roles_model.Flag;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateFlagDto(
        @NotBlank String title
) {
}
