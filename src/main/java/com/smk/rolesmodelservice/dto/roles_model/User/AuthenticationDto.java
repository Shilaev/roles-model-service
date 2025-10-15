package com.smk.rolesmodelservice.dto.roles_model.User;

import com.smk.rolesmodelservice.interfaces.authentication.AuthStrategyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record AuthenticationDto(
        String username,
        String password,
        List<@NotBlank String> namespaceIds,
        @NotNull AuthStrategyType strategy
) {
}
