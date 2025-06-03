package com.smk.rolesmodelservice.dto.aditional_data;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.UUID;

public record ReadLibraryDataDto(
        UUID id,
        JsonNode data
) {
}
