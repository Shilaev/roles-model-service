package com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity;

import com.smk.rolesmodelservice.data.EntityType;

import java.util.UUID;

public record ReadNodeWithEntityDto(
        UUID nodeId,
        UUID entityId,
        EntityType entityType
) {
}
