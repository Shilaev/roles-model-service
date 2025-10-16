package com.smk.rolesmodelservice.dto.roles_model.LibraryData;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.UUID;

public record UpdateLibraryDataDto(
        UUID id,
        String title,
        JsonNode data
) {
}
