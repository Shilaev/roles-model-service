package com.smk.rolesmodelservice.repository.roles_model;

import com.smk.rolesmodelservice.data.roles_model.SituationData;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.ReadSituationDataDto;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Repository
public interface SituationDataRepository extends R2dbcRepository<SituationData, UUID> {
    Mono<ReadSituationDataDto> readSituationDataById(UUID id);

    @Query("SELECT * FROM roles_model.situation_data f WHERE f.id IN (:ids)")
    Flux<ReadSituationDataDto> readAllSituationDataById(List<UUID> ids);
}
