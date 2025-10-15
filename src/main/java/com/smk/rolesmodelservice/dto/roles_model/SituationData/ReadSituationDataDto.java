package com.smk.rolesmodelservice.dto.roles_model.SituationData;

import java.time.ZonedDateTime;
import java.util.UUID;

public record ReadSituationDataDto(
        UUID id,
        String title,
        String varcharValue,
        String textValue,
        int intValue,
        ZonedDateTime timestampValue,
        float floatValue,
        UUID uuidValue,
        UUID namespaceId
) {
}
