package com.smk.rolesmodelservice.dto.roles_model.Flag;

import java.util.UUID;

public record ReadFlagDto(
        UUID id,
        String title,
        Boolean booleanValue
) {
}
