package com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity;

import java.util.UUID;

public record ReadNodeWithContentDto(
        UUID nodeId,
        UUID contentId
) {
}
