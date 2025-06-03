package com.smk.rolesmodelservice.dto.aditional_data;

import java.util.UUID;

public record ReadFlagDto(
        UUID id,
        String title,
        Boolean booleanValue
) {
}
