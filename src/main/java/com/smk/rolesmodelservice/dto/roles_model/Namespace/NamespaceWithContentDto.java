package com.smk.rolesmodelservice.dto.roles_model.Namespace;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record NamespaceWithContentDto (
        UUID namespaceId,
        Map<UUID, Boolean> userFlags,
        List<UUID> situationData,
        List<UUID> libraryData,
        List<UUID> privileges,
        List<UUID> nodes
) {
}
