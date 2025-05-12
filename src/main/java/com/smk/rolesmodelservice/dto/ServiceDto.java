package com.smk.rolesmodelservice.dto;

import java.util.UUID;

public record ServiceDto(
        UUID id,
        String title,
        String description
) {
}
