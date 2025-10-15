package com.smk.rolesmodelservice.dto.roles_model_link.LibraryDataToEntity;

import com.smk.rolesmodelservice.data.DBEntityType;

import java.util.UUID;

public record CreateLibraryDataToEntityDto(
        UUID libraryDataId,
        UUID entityId,
        DBEntityType DBEntityType
) {
}
