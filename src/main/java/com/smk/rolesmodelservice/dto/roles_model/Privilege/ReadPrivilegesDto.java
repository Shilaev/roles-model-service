package com.smk.rolesmodelservice.dto.roles_model.Privilege;

import java.util.UUID;

public record ReadPrivilegesDto(
        UUID id,
        String title
) {
}
