package com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity;

import com.smk.rolesmodelservice.data.EntityType;

import java.util.UUID;

public record CreateFlagToEntityDto(
        UUID flagId,
        UUID entityId,
        Boolean booleanValue,
        EntityType entityType
) {
}
