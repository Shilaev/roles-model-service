package com.smk.rolesmodelservice.dto.roles_model_link.PrivilegeToEntity;

import com.smk.rolesmodelservice.data.EntityType;

import java.util.UUID;

public record CreatePrivilegeToEntityDto(
        UUID privilegeId,
        UUID entityId,
        EntityType entityType
) {
}
