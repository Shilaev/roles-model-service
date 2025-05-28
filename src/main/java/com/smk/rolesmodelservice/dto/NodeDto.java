package com.smk.rolesmodelservice.dto;

import java.util.UUID;

public record NodeDto(
        UUID id,
        String title,
        String type,
        UUID parentId,
        String path
) {
}
