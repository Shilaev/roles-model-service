package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.NodeToEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

import java.util.UUID;

public interface NodeToEntityRepository extends R2dbcRepository<NodeToEntity, UUID> {
}
