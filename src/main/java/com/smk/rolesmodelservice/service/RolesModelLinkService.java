package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.data.roles_model.*;
import com.smk.rolesmodelservice.data.roles_model_link.FlagToEntity;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.CreateFlagToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.LibraryData.CreateLibraryDataToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.LibraryData.ReadLibraryDataToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NamespaceToEntity.CreateNamespaceToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NamespaceToEntity.ReadNamespaceToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.CreateNodeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.ReadNodeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.PrivilegeToEntity.CreatePrivilegeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.PrivilegeToEntity.ReadPrivilegeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.SituationDataToEntity.CreateSituationDataToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.SituationDataToEntity.ReadSituationDataToEntityDto;
import com.smk.rolesmodelservice.repository.roles_model_link.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RolesModelLinkService {
    //region ========================= Autowired components =========================

    private final FlagToEntityRepository flagToEntityRepository;
    private final LibraryDataToEntityRepository libraryDataToEntityRepository;
    private final NamespaceToEntityRepository namespaceToEntityRepository;
    private final NodeToEntityRepository nodeToEntityRepository;
    private final PrivilegeToEntityRepository privilegeToEntityRepository;
    private final SituationDataToEntityRepository situationDataToEntityRepository;

    //endregion

    //region ========================= FlagToEntity Methods =========================

    // create
    protected Mono<ReadFlagToEntityDto> createFlagToEntity(CreateFlagToEntityDto dto) {
        return flagToEntityRepository.save(new FlagToEntity(
                        dto.flagId(),
                        dto.entityId()
                ))
                .onErrorMap(e -> new RuntimeException("Ошибка при сохранении связки флаг - сущность", e))
                .map(savedFlagToEntity -> new ReadFlagToEntityDto(
                        savedFlagToEntity.getFlagId(),
                        savedFlagToEntity.getEntityId()));
    }

    protected Flux<ReadFlagToEntityDto> createFlagToEntity(List<CreateFlagToEntityDto> dtos) {
        return Flux.fromIterable(dtos)
                .flatMap(this::createFlagToEntity)
                .onErrorMap(e -> new RuntimeException("Ошибка при сохранении связки флаг - сущность", e));
    }

    // read
    protected Mono<ReadFlagToEntityDto> readFlagToEntityById(UUID flagId, UUID entityId) {
        return flagToEntityRepository.readFlagToEntityByFlagIdAndEntityId(flagId, entityId);
    }

    protected Flux<ReadFlagToEntityDto> readFlagToEntityById(Map<UUID, UUID> flagAndEntityMap) {
        return Flux.fromIterable(flagAndEntityMap.entrySet()).flatMap(entryMap ->
                readFlagToEntityById(entryMap.getKey(), entryMap.getValue()));
    }

    // update
    // delete

    //endregion

    //region ========================= LibraryDataToEntity Methods =========================

    // create
    protected Mono<ReadLibraryDataToEntityDto> createLibraryDataToEntity(CreateLibraryDataToEntityDto dto) {
        return Mono.just(new ReadLibraryDataToEntityDto()); //todo
    }

    protected Flux<ReadLibraryDataToEntityDto> createLibraryDataToEntity(List<CreateLibraryDataToEntityDto> dtos) {
        return Flux.just(new ReadLibraryDataToEntityDto()); //todo
    }

    // read
    protected Mono<ReadLibraryDataToEntityDto> readLibraryDataToEntityById(UUID id) {
        return Mono.just(new ReadLibraryDataToEntityDto()); //todo
    }

    protected Flux<ReadLibraryDataToEntityDto> readLibraryDataToEntityById(List<UUID> ids) {
        return Flux.just(new ReadLibraryDataToEntityDto()); //todo
    }

    // update
    // delete

    //endregion

    //region ========================= NamespaceToEntity Methods =========================

    // create
    protected Mono<ReadNamespaceToEntityDto> createNamespaceToEntity(CreateNamespaceToEntityDto dto) {
        return Mono.just(new ReadNamespaceToEntityDto()); //todo
    }

    protected Flux<ReadNamespaceToEntityDto> createNamespaceToEntity(List<CreateNamespaceToEntityDto> dtos) {
        return Flux.just(new ReadNamespaceToEntityDto()); //todo
    }

    // read
    protected Mono<ReadNamespaceToEntityDto> readNamespaceToEntityById(UUID id) {
        return Mono.just(new ReadNamespaceToEntityDto()); //todo
    }

    protected Flux<ReadNamespaceToEntityDto> readNamespaceToEntityById(List<UUID> ids) {
        return Flux.just(new ReadNamespaceToEntityDto()); //todo
    }

    // update
    // delete

    //endregion

    //region ========================= NodeToEntity Methods =========================

    // create
    protected Mono<ReadNodeToEntityDto> createNodeToEntity(CreateNodeToEntityDto dto) {
        return Mono.just(new ReadNodeToEntityDto()); //todo
    }

    protected Flux<ReadNodeToEntityDto> createNodeToEntity(List<CreateNodeToEntityDto> dtos) {
        return Flux.just(new ReadNodeToEntityDto()); //todo
    }

    // read
    protected Mono<ReadNodeToEntityDto> readNodeToEntityById(UUID id) {
        return Mono.just(new ReadNodeToEntityDto()); //todo
    }

    protected Flux<ReadNodeToEntityDto> readNodeToEntityById(List<UUID> ids) {
        return Flux.just(new ReadNodeToEntityDto()); //todo
    }

    // update
    // delete

    //endregion

    //region ========================= PrivilegeToEntity Methods =========================

    // create
    protected Mono<ReadPrivilegeToEntityDto> createPrivilegeToEntity(CreatePrivilegeToEntityDto dto) {
        return Mono.just(new ReadPrivilegeToEntityDto()); //todo
    }

    protected Flux<ReadPrivilegeToEntityDto> createPrivilegeToEntity(List<CreatePrivilegeToEntityDto> dtos) {
        return Flux.just(new ReadPrivilegeToEntityDto()); //todo
    }

    // read
    protected Mono<ReadPrivilegeToEntityDto> readPrivilegeToEntityById(UUID id) {
        return Mono.just(new ReadPrivilegeToEntityDto()); //todo
    }

    protected Flux<ReadPrivilegeToEntityDto> readPrivilegeToEntityById(List<UUID> ids) {
        return Flux.just(new ReadPrivilegeToEntityDto()); //todo
    }

    // update
    // delete

    //endregion

    //region ========================= SituationDataToEntity Methods =========================

    // create
    protected Mono<ReadSituationDataToEntityDto> createSituationDataToEntity(CreateSituationDataToEntityDto dto) {
        return Mono.just(new ReadSituationDataToEntityDto()); //todo
    }

    protected Flux<ReadSituationDataToEntityDto> createSituationDataToEntity(List<CreateSituationDataToEntityDto> dtos) {
        return Flux.just(new ReadSituationDataToEntityDto()); //todo
    }

    // read
    protected Mono<ReadSituationDataToEntityDto> readSituationDataToEntityById(UUID id) {
        return Mono.just(new ReadSituationDataToEntityDto()); //todo
    }

    protected Flux<ReadSituationDataToEntityDto> readSituationDataToEntityById(List<UUID> ids) {
        return Flux.just(new ReadSituationDataToEntityDto()); //todo
    }

    // update
    // delete

    //endregion

    //region ========================= Utilities Methods =========================

    protected <T> Object addManyToManyLink(List<UUID> objectId, List<UUID> entityId,
                                           Object objectClass, Object entityClass) {
        if (objectClass instanceof Flag) {
            return new ReadFlagToEntityDto(null, null); //todo
        } else if (objectClass instanceof LibraryData) {
            return new ReadLibraryDataToEntityDto(); //todo
        } else if (objectClass instanceof Namespace) {
            return new ReadNamespaceToEntityDto(); //todo
        } else if (objectClass instanceof Node) {
            return new ReadNodeToEntityDto(); //todo
        } else if (objectClass instanceof Privilege) {
            return new ReadPrivilegeToEntityDto(); //todo
        } else if (objectClass instanceof SituationData) {
            return new ReadSituationDataToEntityDto(); //todo
        }
        return null;
    }

    //endregion
}