package com.smk.rolesmodelservice.dto;

import java.util.UUID;

public record PrivilegeDto(
        UUID id,
        String title
) {
}
