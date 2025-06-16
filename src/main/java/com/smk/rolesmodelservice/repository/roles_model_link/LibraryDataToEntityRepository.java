package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.LibraryDataToEntity;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.UUID;

public interface LibraryDataToEntityRepository extends R2dbcRepository<LibraryDataToEntity, UUID> {
    Mono<ReadFlagToEntityDto> readLibraryDataToEntityByLibraryDataIdAndEntityId(UUID libraryDataId, UUID entityId);
}
