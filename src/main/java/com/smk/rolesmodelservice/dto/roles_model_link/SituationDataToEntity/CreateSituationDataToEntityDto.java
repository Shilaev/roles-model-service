package com.smk.rolesmodelservice.dto.roles_model_link.SituationDataToEntity;

import com.smk.rolesmodelservice.data.DBEntityType;

import java.util.UUID;

public record CreateSituationDataToEntityDto(
        UUID situationDataId,
        UUID entityId,
        DBEntityType DBEntityType
) {
}
