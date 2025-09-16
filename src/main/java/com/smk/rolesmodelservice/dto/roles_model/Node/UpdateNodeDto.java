package com.smk.rolesmodelservice.dto.roles_model.Node;

import java.util.UUID;

public record UpdateNodeDto(
        UUID id,
        String title,
        String type,
        UUID parentId,
        UUID namespace
) {
}
