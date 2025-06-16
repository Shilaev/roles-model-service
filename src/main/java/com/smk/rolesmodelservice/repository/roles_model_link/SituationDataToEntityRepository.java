package com.smk.rolesmodelservice.repository.roles_model_link;

import com.smk.rolesmodelservice.data.roles_model_link.SituationDataToEntity;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.ReadSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model_link.SituationDataToEntity.ReadSituationDataToEntityDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface SituationDataToEntityRepository extends R2dbcRepository<SituationDataToEntity, UUID> {
    Mono<ReadSituationDataToEntityDto> readSituationDataToEntityBySituationDataIdAndEntityId(UUID situationDataId, UUID entityId);
}
