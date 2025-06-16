package com.smk.rolesmodelservice.dto.roles_model.Node;

import java.util.UUID;

public record ReadNodesDto(
        UUID id,
        String title,
        String type,
        UUID parentId
) {
}
