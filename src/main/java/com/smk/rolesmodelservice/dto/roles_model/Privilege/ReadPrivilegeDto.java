package com.smk.rolesmodelservice.dto.roles_model.Privilege;

import java.util.UUID;

public record ReadPrivilegeDto(
        UUID id,
        String title,
        UUID namespaceId
) {
}
