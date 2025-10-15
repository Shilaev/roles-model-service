package com.smk.rolesmodelservice.dto.roles_model.LibraryData;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.UUID;

public record CreateLibraryDataDto(
        String title,
        JsonNode data,
        UUID namespaceId
) {
}
