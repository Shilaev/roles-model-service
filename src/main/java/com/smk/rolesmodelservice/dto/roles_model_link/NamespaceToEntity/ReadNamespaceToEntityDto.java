package com.smk.rolesmodelservice.dto.roles_model_link.NamespaceToEntity;

import java.util.UUID;

public record ReadNamespaceToEntityDto(
        UUID namespaceId,
        UUID entityId
) {
}
