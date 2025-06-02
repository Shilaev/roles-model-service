package com.smk.rolesmodelservice.dto;

import com.smk.rolesmodelservice.dto.user.ReadUserDto;

import java.util.List;
import java.util.UUID;

public record UserInsideNodeDto(
        UUID nodeId,
        List<ReadUserDto> readUserDtoList
) {
}
