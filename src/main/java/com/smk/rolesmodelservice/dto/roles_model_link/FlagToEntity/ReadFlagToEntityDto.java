package com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity;

import com.smk.rolesmodelservice.data.EntityType;

import java.util.UUID;

public record ReadFlagToEntityDto(
        UUID flagId,
        UUID entityId,
        Boolean booleanValue,
        EntityType entityType
) {
}
