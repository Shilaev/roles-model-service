package com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity;

import com.smk.rolesmodelservice.data.DBEntityType;

import java.util.UUID;

public record CreateNodeToEntityDto(
        UUID nodeId,
        UUID entityId,
        DBEntityType dBEntityType
) {
}
