package com.smk.rolesmodelservice.dto;

import java.util.List;
import java.util.UUID;

public record CreateUserInsideNodeDto(
        UUID nodeId,
        List<CreateUserDto> userDtoList
) {
}
