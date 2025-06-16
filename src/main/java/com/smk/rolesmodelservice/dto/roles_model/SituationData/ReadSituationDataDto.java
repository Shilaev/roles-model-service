package com.smk.rolesmodelservice.dto.roles_model.SituationData;

import java.util.UUID;

public record ReadSituationDataDto(
        UUID id,
        String title,
        String varcharValue,
        String intValue
) {
}
