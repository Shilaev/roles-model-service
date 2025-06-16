package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.LibraryDataToEntity;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.LibraryData.ReadLibraryDataToEntityDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.UUID;

@Repository
public interface LibraryDataToEntityRepository extends R2dbcRepository<LibraryDataToEntity, UUID> {
    Mono<ReadLibraryDataToEntityDto> readLibraryDataToEntityByLibraryDataIdAndEntityId(UUID libraryDataId, UUID entityId);
}