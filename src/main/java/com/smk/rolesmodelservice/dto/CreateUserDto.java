package com.smk.rolesmodelservice.dto;

import com.fasterxml.jackson.databind.JsonNode;

public record CreateUserDto(
        String username,
        JsonNode data
) {
}
