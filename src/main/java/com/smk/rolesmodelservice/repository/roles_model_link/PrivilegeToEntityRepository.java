package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.PrivilegeToEntity;
import com.smk.rolesmodelservice.dto.roles_model_link.PrivilegeToEntity.ReadPrivilegeToEntityDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface PrivilegeToEntityRepository extends R2dbcRepository<PrivilegeToEntity, UUID> {
    Mono<ReadPrivilegeToEntityDto> readPrivilegeToEntityByPrivilegeIdAndEntityId(UUID privilegeId, UUID entityId);
}
