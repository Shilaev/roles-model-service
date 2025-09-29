package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.NodeToEntity;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.ReadNodeToEntityDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface NodeToEntityRepository extends R2dbcRepository<NodeToEntity, UUID> {
    Mono<ReadNodeToEntityDto> readNodeToEntitiesByNodeIdAndEntityId(UUID nodeId, UUID entityId);

    Flux<NodeToEntity> getNodeToEntityByNodeId(UUID nodeId);
}
