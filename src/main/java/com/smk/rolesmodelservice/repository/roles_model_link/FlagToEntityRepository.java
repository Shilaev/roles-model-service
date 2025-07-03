package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.FlagToEntity;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Repository
public interface FlagToEntityRepository extends R2dbcRepository<FlagToEntity, UUID> {
    Mono<ReadFlagToEntityDto> readFlagToEntityByFlagIdAndEntityId(UUID flagId, UUID entityId);
}
