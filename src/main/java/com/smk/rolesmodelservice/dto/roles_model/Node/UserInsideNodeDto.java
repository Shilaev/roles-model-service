package com.smk.rolesmodelservice.dto.roles_model.Node;

import com.smk.rolesmodelservice.dto.roles_model.User.ReadUserDto;

import java.util.List;
import java.util.UUID;

public record UserInsideNodeDto(
        UUID nodeId,
        List<ReadUserDto> readUserWithoutFlagDtoList
) {
}
