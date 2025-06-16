package com.smk.rolesmodelservice.dto.roles_model_link.LibraryData;

import java.util.UUID;

public record CreateLibraryDataToEntityDto(
        UUID libraryDataId,
        UUID entityId
) {
}
