package com.smk.rolesmodelservice.dto.roles_model.LibraryData;

import com.fasterxml.jackson.databind.JsonNode;

public record CreateLibraryDataDto(
        String title,
        JsonNode data
) {
}
