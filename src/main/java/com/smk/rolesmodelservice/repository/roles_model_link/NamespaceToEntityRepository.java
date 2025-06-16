package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.NamespaceToEntity;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NamespaceToEntity.ReadNamespaceToEntityDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface NamespaceToEntityRepository extends R2dbcRepository<NamespaceToEntity, UUID> {
    Mono<ReadNamespaceToEntityDto> readNamespaceToEntityByNamespaceIdAndEntityId(UUID namespaceId, UUID entityId);
}
