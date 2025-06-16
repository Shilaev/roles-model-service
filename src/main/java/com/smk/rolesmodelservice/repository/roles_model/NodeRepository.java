package com.smk.rolesmodelservice.repository.roles_model;

import com.smk.rolesmodelservice.data.roles_model.Node;
import com.smk.rolesmodelservice.dto.roles_model.Node.CreateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.ReadNodesDto;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Repository
public interface NodeRepository extends R2dbcRepository<Node, UUID> {
    Mono<ReadNodesDto> readNodeById(UUID id);

    Mono<ReadNodesDto> readNodeByTitle(String title);

    @Query("SELECT * FROM roles_model.nodes f WHERE f.id IN (:ids)")
    Flux<ReadNodesDto> readNodeById(List<UUID> ids);
}
