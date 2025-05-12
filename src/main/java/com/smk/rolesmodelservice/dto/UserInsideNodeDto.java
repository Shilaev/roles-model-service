package com.smk.rolesmodelservice.dto;

import java.util.List;
import java.util.UUID;

public record UserInsideNodeDto(
        UUID nodeId,
        List<UserDto> userDtoList
) {
}
