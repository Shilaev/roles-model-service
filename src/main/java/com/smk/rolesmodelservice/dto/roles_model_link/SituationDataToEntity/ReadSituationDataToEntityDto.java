package com.smk.rolesmodelservice.dto.roles_model_link.SituationDataToEntity;

import java.util.UUID;

public record ReadSituationDataToEntityDto(
        UUID situationDataId,
        UUID entityId
) {
}
