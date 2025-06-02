package com.smk.rolesmodelservice.dto.user;

import jakarta.validation.constraints.NotBlank;

public record AuthenticateUserDto(
        @NotBlank String username,
        @NotBlank String password
) {
}
