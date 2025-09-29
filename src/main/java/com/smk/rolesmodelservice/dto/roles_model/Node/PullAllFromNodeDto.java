package com.smk.rolesmodelservice.dto.roles_model.Node;

import java.util.List;
import java.util.UUID;

public record PullAllFromNodeDto(
        List<UUID> privileges,
        List<UUID> nodes,
        List<UUID> users
) {
}
