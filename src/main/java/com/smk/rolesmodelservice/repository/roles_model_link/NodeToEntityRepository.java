package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.NodeToEntity;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.ReadNodeWithEntityDto;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Repository
public interface NodeToEntityRepository extends R2dbcRepository<NodeToEntity, UUID> {
    Mono<ReadNodeWithEntityDto> readNodeToEntitiesByNodeIdAndEntityId(UUID nodeId, UUID entityId);

    @Query("select ne.entity_id from roles_model_link.nodes_entities ne where node_id = :id")
    Flux<UUID> getAllEntitiesIdsFromNode(UUID id);
}
