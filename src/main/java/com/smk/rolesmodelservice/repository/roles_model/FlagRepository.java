package com.smk.rolesmodelservice.repository.roles_model;

import com.smk.rolesmodelservice.data.roles_model.Flag;
import com.smk.rolesmodelservice.dto.roles_model.Flag.ReadFlagDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Repository
public interface FlagRepository extends R2dbcRepository<Flag, UUID> {
    Mono<ReadFlagDto> readFlagById(UUID id);

    Flux<ReadFlagDto> readFlagsById(List<UUID> ids);
}
