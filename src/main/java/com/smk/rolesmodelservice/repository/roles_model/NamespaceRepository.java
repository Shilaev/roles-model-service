package com.smk.rolesmodelservice.repository.roles_model;

import com.smk.rolesmodelservice.data.roles_model.Namespace;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Repository
public interface NamespaceRepository extends R2dbcRepository<Namespace, UUID> {
    Mono<ReadNamespaceDto> readNamespaceById(UUID id);

    Mono<ReadNamespaceDto> readNamespaceByTitle(String title);

    @Query("SELECT * FROM roles_model.namespaces f WHERE f.id IN (:ids)")
    Flux<ReadNamespaceDto> readNamespacesById(List<UUID> ids);
}
