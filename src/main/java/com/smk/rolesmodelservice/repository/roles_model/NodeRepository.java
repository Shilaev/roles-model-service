package com.smk.rolesmodelservice.repository.roles_model;

import com.smk.rolesmodelservice.data.roles_model.Node;
import com.smk.rolesmodelservice.dto.roles_model.Node.NodeDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface NodeRepository extends R2dbcRepository<Node, UUID> {
    Mono<NodeDto> readNodeById(UUID id);

    Mono<NodeDto> readNodeByTitle(String title);
}
