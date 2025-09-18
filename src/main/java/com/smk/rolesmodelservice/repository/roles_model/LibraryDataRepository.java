package com.smk.rolesmodelservice.repository.roles_model;

import com.smk.rolesmodelservice.data.roles_model.LibraryData;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.ReadLibraryDataDto;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Repository
public interface LibraryDataRepository extends R2dbcRepository<LibraryData, UUID> {
    Mono<ReadLibraryDataDto> readLibraryDataById(UUID id);

    @Query("SELECT * FROM roles_model.library_data ld WHERE ld.id IN (:ids)")
    Flux<ReadLibraryDataDto> readLibraryDataById(List<UUID> ids);
}
