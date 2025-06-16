package com.smk.rolesmodelservice.dto.roles_model.User;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record AuthenticateUserDto(
        @NotBlank String username,
        @NotBlank String password,
        List<@NotBlank String> namespaceName
) {
}
