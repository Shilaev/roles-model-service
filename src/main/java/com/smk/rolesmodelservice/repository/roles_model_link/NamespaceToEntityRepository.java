package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.NamespaceToEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

import java.util.UUID;

public interface NamespaceToEntityRepository extends R2dbcRepository<NamespaceToEntity, UUID> {
}
