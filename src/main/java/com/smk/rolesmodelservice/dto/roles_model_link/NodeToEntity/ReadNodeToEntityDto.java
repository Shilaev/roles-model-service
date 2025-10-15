package com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity;

import com.smk.rolesmodelservice.data.DBEntityType;

import java.util.UUID;

public record ReadNodeToEntityDto(
        UUID nodeId,
        UUID entityId,
        DBEntityType dBEntityType
) {
}
