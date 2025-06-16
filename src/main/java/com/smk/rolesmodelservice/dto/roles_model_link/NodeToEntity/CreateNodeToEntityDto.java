package com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity;

import java.util.UUID;

public record CreateNodeToEntityDto(
        UUID nodeId,
        UUID entityId
) {
}
