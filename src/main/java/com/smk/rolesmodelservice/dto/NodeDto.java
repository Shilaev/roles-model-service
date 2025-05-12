package com.smk.rolesmodelservice.dto;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;

import java.util.UUID;

public record NodeDto(
        UUID id,
        String title,
        String type,
        UUID parentId,
        String path
) {
}
