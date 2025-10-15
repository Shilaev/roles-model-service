package com.smk.rolesmodelservice.dto.roles_model_link.NamespaceToEntity;

import com.smk.rolesmodelservice.data.DBEntityType;

import java.util.UUID;

public record CreateNamespaceToEntityDto(
        UUID namespaceId,
        UUID entityId,
        DBEntityType DBEntityType
) {
}
