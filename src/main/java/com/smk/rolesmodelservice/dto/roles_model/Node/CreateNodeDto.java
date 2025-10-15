package com.smk.rolesmodelservice.dto.roles_model.Node;

import java.util.UUID;

public record CreateNodeDto(
        String title,
        String type,
        UUID parentId,
        UUID namespaceId
) {
}
