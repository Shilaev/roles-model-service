package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.FlagToEntity;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface FlagToEntityRepository extends R2dbcRepository<FlagToEntity, UUID> {
    Mono<ReadFlagToEntityDto> readFlagToEntityByFlagIdAndEntityId(UUID flagId, UUID entityId);
}
