package com.smk.rolesmodelservice.dto.roles_model.User;

import jakarta.validation.constraints.NotBlank;

public record AuthenticateUserDto(
        @NotBlank String username,
        @NotBlank String password,
        @NotBlank String namespaceName
) {
}
