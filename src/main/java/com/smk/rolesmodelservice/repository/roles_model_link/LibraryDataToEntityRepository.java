package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.LibraryDataToEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

import java.util.UUID;

public interface LibraryDataToEntityRepository extends R2dbcRepository<LibraryDataToEntity, UUID> {
}
