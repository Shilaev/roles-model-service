package com.smk.rolesmodelservice.dto.roles_model_link.SituationDataToEntity;

import com.smk.rolesmodelservice.data.EntityType;

import java.util.List;
import java.util.UUID;

public record CreateSituationDataToEntityDto(
        UUID situationDataId,
        UUID entityId,
        EntityType entityType
) {
}
