package com.smk.rolesmodelservice.dto.roles_model_link.PrivilegeToEntity;

import java.util.UUID;

public record CreatePrivilegeToEntityDto(
        UUID privilegeId,
        UUID entityId
) {
}
