package com.smk.rolesmodelservice.dto;

import java.util.UUID;

public record CreateUserInsideNodeDto(
        UUID nodeId,
        CreateUserDto createUserDto
) {
}
