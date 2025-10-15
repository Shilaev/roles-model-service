package com.smk.rolesmodelservice.dto.roles_model.Privilege;

import java.util.UUID;

public record CreatePrivilegeDto(
        String title,
        UUID namespaceId
) {
}
