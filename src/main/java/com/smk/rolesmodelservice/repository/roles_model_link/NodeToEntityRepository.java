package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.NodeToEntity;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.ReadNodeToEntityDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface NodeToEntityRepository extends R2dbcRepository<NodeToEntity, UUID> {
    Mono<ReadNodeToEntityDto> readNodeToEntitiesByNodeIdAndEntityId(UUID nodeId, UUID entityId);
}
