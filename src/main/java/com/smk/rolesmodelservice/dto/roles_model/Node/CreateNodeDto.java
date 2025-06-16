package com.smk.rolesmodelservice.dto.roles_model.Node;

import java.util.UUID;

public record CreateNodeDto(
        UUID id,
        String title,
        String type,
        UUID parentId,
        String path
) {
}
