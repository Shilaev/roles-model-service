package com.smk.rolesmodelservice;

import com.smk.rolesmodelservice.data.roles_model.Namespace;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface NamespaceRepository extends R2dbcRepository<Namespace, UUID> {

    @Query("insert into roles_model.namespaces (id, title, description) VALUES (:id, :name, :description) returning *")
    Mono<Namespace> save(UUID id, String name, String description);

}
