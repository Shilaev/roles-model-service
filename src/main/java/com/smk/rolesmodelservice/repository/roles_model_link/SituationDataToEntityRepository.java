package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.SituationDataToEntity;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.ReadSituationDataDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface SituationDataToEntityRepository extends R2dbcRepository<SituationDataToEntity, UUID> {
    Mono<ReadSituationDataDto> readSituationDataToEntityBySituationDataIdAndEntityId(UUID situationDataId, UUID entityId);
}
