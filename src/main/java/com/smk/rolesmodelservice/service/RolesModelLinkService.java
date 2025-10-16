package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.data.DBEntityType;
import com.smk.rolesmodelservice.data.roles_model.*;
import com.smk.rolesmodelservice.data.roles_model_link.*;
import com.smk.rolesmodelservice.dto.roles_model.Node.PullAllFromNodeDto;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.CreateFlagToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.LibraryDataToEntity.CreateLibraryDataToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.LibraryDataToEntity.ReadLibraryDataToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NamespaceToEntity.CreateNamespaceToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NamespaceToEntity.ReadNamespaceToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.CreateNodeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.ReadNodeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.PrivilegeToEntity.CreatePrivilegeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.PrivilegeToEntity.ReadPrivilegeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.SituationDataToEntity.CreateSituationDataToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.SituationDataToEntity.ReadSituationDataToEntityDto;
import com.smk.rolesmodelservice.exception_handling.exception.DBException;
import com.smk.rolesmodelservice.repository.roles_model_link.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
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

    //todo: Добавить проверку существования, при добавлении любой связи
    //todo: Запретить создавать связь Namespace To Namespace

    //region ========================= NamespaceToEntity Methods =========================

    /**
     * Создает связь между пространством имен и сущностью.
     *
     * @param dto Данные для создания связи.
     * @return Mono с DTO созданной связи.
     */
    protected Mono<ReadNamespaceToEntityDto> createNamespaceToEntity(CreateNamespaceToEntityDto dto) {
        if (dto.DBEntityType().equals(DBEntityType.Namespace))
            throw new DBException("Ошибка при сохранении связки пространство имен - сущность",
                    new Throwable("Нельзя положить namespaceId в другой namespaceId"));
        return namespaceToEntityRepository.save(new NamespaceToEntity(
                        dto.namespaceId(),
                        dto.entityId(),
                        dto.DBEntityType()
                )).onErrorMap(e -> new DBException("Ошибка при сохранении связки пространство имен - сущность", e.getCause()))
                .map(savedNamespaceToEntity -> new ReadNamespaceToEntityDto(
                        savedNamespaceToEntity.getNamespaceId(),
                        savedNamespaceToEntity.getEntityId(),
                        savedNamespaceToEntity.getDBEntityType()));
    }

    /**
     * Создает несколько связей между пространствами имен и сущностями.
     *
     * @param dtos Список данных для создания связей.
     * @return Flux с DTO созданных связей.
     */
    protected Flux<ReadNamespaceToEntityDto> createNamespaceToEntity(List<CreateNamespaceToEntityDto> dtos) {
        return Flux.fromIterable(dtos)
                .flatMap(this::createNamespaceToEntity)
                .onErrorMap(e -> new DBException("Ошибка при сохранении связки пространство имен - сущность", e.getCause()));
    }

    /**
     * Читает связь между пространством имен и сущностью по их идентификаторам.
     *
     * @param namespaceId Идентификатор пространства имен.
     * @param entityId    Идентификатор сущности.
     * @return Mono с DTO найденной связи.
     */
    public Mono<ReadNamespaceToEntityDto> readNamespaceToEntityById(UUID namespaceId, UUID entityId) {
        return namespaceToEntityRepository.readNamespaceToEntityByNamespaceIdAndEntityId(namespaceId, entityId)
                .switchIfEmpty(Mono.error(new DBException("Связь пространство имен - сущность не найдена по ID: " + namespaceId)));
    }

    /**
     * Читает связи между пространствами имен и сущностями по их идентификаторам.
     *
     * @param namespaceAndEntityMap Карта идентификаторов пространств имен и сущностей.
     * @return Flux с DTO найденных связей.
     */
    public Flux<ReadNamespaceToEntityDto> readNamespaceToEntityById(Map<UUID, UUID> namespaceAndEntityMap) {
        return Flux.fromIterable(namespaceAndEntityMap.entrySet()).flatMap(entryMap ->
                readNamespaceToEntityById(entryMap.getKey(), entryMap.getValue()));
    }

    public Mono<ReadNamespaceToEntityDto> getNamespaceToEntityByEntityId(UUID entityId) {
        return namespaceToEntityRepository.readNamespaceToEntitiesByEntityId(entityId);
    }

    // update
    // delete

    //endregion

    //region ========================= NodeToEntity Methods =========================

    /**
     * Создает связь между узлом и сущностью.
     *
     * @param dto Данные для создания связи.
     * @return Mono с DTO созданной связи.
     */
    public Mono<ReadNodeToEntityDto> createNodeToEntity(CreateNodeToEntityDto dto) {
        return nodeToEntityRepository.save(new NodeToEntity(
                        dto.nodeId(),
                        dto.entityId(),
                        dto.dBEntityType()
                )).onErrorMap(e -> new DBException("Ошибка при сохранении связки узел - сущность", e.getCause()))
                .map(savedNodeToEntity -> new ReadNodeToEntityDto(
                        savedNodeToEntity.getNodeId(),
                        savedNodeToEntity.getEntityId(),
                        savedNodeToEntity.getDBEntityType()));
    }

    /**
     * Создает несколько связей между узлами и сущностями.
     *
     * @param dtos Список данных для создания связей.
     * @return Flux с DTO созданных связей.
     */
    public Flux<ReadNodeToEntityDto> createNodeToEntity(List<CreateNodeToEntityDto> dtos) {
        return Flux.fromIterable(dtos)
                .flatMap(this::createNodeToEntity)
                .onErrorMap(e -> new DBException("Ошибка при сохранении связки узел - сущность", e.getCause()));
    }

    /**
     * Читает связь между узлом и сущностью по их идентификаторам.
     *
     * @param nodeId   Идентификатор узла.
     * @param entityId Идентификатор сущности.
     * @return Mono с DTO найденной связи.
     */
    public Mono<ReadNodeToEntityDto> readNodeToEntityById(UUID nodeId, UUID entityId) {
        return nodeToEntityRepository.readNodeToEntitiesByNodeIdAndEntityId(nodeId, entityId)
                .switchIfEmpty(Mono.error(new DBException("Связь узел - сущность не найдена по ID: " + "nodeId " + nodeId + " entityId " + "entityId"))
                );
    }

    public Mono<PullAllFromNodeDto> getAllEntitiesIdsFromNode(UUID id) {
        Flux<NodeToEntity> nodeToEntityByNodeId = nodeToEntityRepository.getNodeToEntityByNodeId(id);

        return nodeToEntityByNodeId
                .reduce(new PullAllFromNodeDto(new ArrayList<>(), new ArrayList<>(), new ArrayList<>()),
                        (pullAllFromNodeDto, nodeToEntity) -> {
                            if (nodeToEntity.getDBEntityType().equals(DBEntityType.Privilege)) {
                                pullAllFromNodeDto.privileges().add(nodeToEntity.getEntityId());
                            } else if (nodeToEntity.getDBEntityType().equals(DBEntityType.Node)) {
                                pullAllFromNodeDto.nodes().add(nodeToEntity.getEntityId());
                            } else if (nodeToEntity.getDBEntityType().equals(DBEntityType.User)) {
                                pullAllFromNodeDto.users().add(nodeToEntity.getEntityId());
                            }
                            return pullAllFromNodeDto;
                        });
    }


    /**
     * Читает связи между узлами и сущностями по их идентификаторам.
     *
     * @param nodeAndEntityMap Карта идентификаторов узлов и сущностей.
     * @return Flux с DTO найденных связей.
     */
    public Flux<ReadNodeToEntityDto> readNodeToEntityById(Map<UUID, UUID> nodeAndEntityMap) {
        return Flux.fromIterable(nodeAndEntityMap.entrySet()).flatMap(entryMap ->
                readNodeToEntityById(entryMap.getKey(), entryMap.getValue()));
    }

    // update
    // delete

    //endregion

    //region ========================= PrivilegeToEntity Methods =========================

    /**
     * Создает связь между привилегией и сущностью.
     *
     * @param dto Данные для создания связи.
     * @return Mono с DTO созданной связи.
     */
    protected Mono<ReadPrivilegeToEntityDto> createPrivilegeToEntity(CreatePrivilegeToEntityDto dto) {
        return privilegeToEntityRepository.save(new PrivilegeToEntity(
                        dto.privilegeId(),
                        dto.entityId(),
                        dto.DBEntityType()
                )).onErrorMap(e -> new DBException("Ошибка при сохранении связки привилегия - сущность", e.getCause()))
                .map(savedPrivilegeToEntity -> new ReadPrivilegeToEntityDto(
                        savedPrivilegeToEntity.getPrivilegeId(),
                        savedPrivilegeToEntity.getEntityId(),
                        savedPrivilegeToEntity.getDBEntityType()));
    }

    /**
     * Создает несколько связей между привилегиями и сущностями.
     *
     * @param dtos Список данных для создания связей.
     * @return Flux с DTO созданных связей.
     */
    protected Flux<ReadPrivilegeToEntityDto> createPrivilegeToEntity(List<CreatePrivilegeToEntityDto> dtos) {
        return Flux.fromIterable(dtos)
                .flatMap(this::createPrivilegeToEntity)
                .onErrorMap(e -> new DBException("Ошибка при сохранении связки привилегия - сущность", e.getCause()));
    }

    /**
     * Читает связь между привилегией и сущностью по их идентификаторам.
     *
     * @param privilegeId Идентификатор привилегии.
     * @param entityId    Идентификатор сущности.
     * @return Mono с DTO найденной связи.
     */
    public Mono<ReadPrivilegeToEntityDto> readPrivilegeToEntityById(UUID privilegeId, UUID entityId) {
        return privilegeToEntityRepository.readPrivilegeToEntityByPrivilegeIdAndEntityId(privilegeId, entityId)
                .switchIfEmpty(Mono.error(new DBException("Связь привилегия - сущность не найдена по ID: " + "privilegeId " + privilegeId + " entityId " + "entityId")));
    }

    /**
     * Читает связи между привилегиями и сущностями по их идентификаторам.
     *
     * @param privilegeAndEntityMap Карта идентификаторов привилегий и сущностей.
     * @return Flux с DTO найденных связей.
     */
    public Flux<ReadPrivilegeToEntityDto> readPrivilegeToEntityById(Map<UUID, UUID> privilegeAndEntityMap) {
        return Flux.fromIterable(privilegeAndEntityMap.entrySet()).flatMap(entryMap ->
                readPrivilegeToEntityById(entryMap.getKey(), entryMap.getValue()));
    }

    // update
    // delete

    //endregion

    //region ========================= FlagToEntity Methods =========================

    /**
     * Создает связь между флагом и сущностью.
     *
     * @param dto Данные для создания связи.
     * @return Mono с DTO созданной связи.
     */
    protected Mono<ReadFlagToEntityDto> createFlagToEntity(CreateFlagToEntityDto dto) {
        return flagToEntityRepository.save(new FlagToEntity(
                        dto.flagId(),
                        dto.entityId(),
                        dto.booleanValue(),
                        dto.DBEntityType()
                ))
                .onErrorMap(e -> new DBException("Ошибка при сохранении связки флаг - сущность", e.getCause()))
                .map(savedFlagToEntity -> new ReadFlagToEntityDto(
                        savedFlagToEntity.getFlagId(),
                        savedFlagToEntity.getEntityId(),
                        savedFlagToEntity.getBooleanValue(),
                        savedFlagToEntity.getDBEntityType()
                ));
    }

    /**
     * Создает несколько связей между флагами и сущностями.
     *
     * @param dtos Список данных для создания связей.
     * @return Flux с DTO созданных связей.
     */
    protected Flux<ReadFlagToEntityDto> createFlagToEntity(List<CreateFlagToEntityDto> dtos) {
        return Flux.fromIterable(dtos)
                .flatMap(this::createFlagToEntity)
                .onErrorMap(e -> new DBException("Ошибка при сохранении связки флаг - сущность", e.getCause()));
    }

    /**
     * Читает связь между флагом и сущностью по их идентификаторам.
     *
     * @param flagId   Идентификатор флага.
     * @param entityId Идентификатор сущности.
     * @return Mono с DTO найденной связи.
     */
    public Mono<ReadFlagToEntityDto> readFlagToEntityById(UUID flagId, UUID entityId) {
        return flagToEntityRepository.readFlagToEntityByFlagIdAndEntityId(flagId, entityId)
                .switchIfEmpty(Mono.error(new DBException("Связь флаг - сущность не найдена по ID: " + flagId)));
    }

    /**
     * Читает связи между флагами и сущностями по их идентификаторам.
     *
     * @param flagAndEntityMap Карта идентификаторов флагов и сущностей.
     * @return Flux с DTO найденных связей.
     */
    public Flux<ReadFlagToEntityDto> readFlagToEntityById(Map<UUID, UUID> flagAndEntityMap) {
        return Flux.fromIterable(flagAndEntityMap.entrySet()).flatMap(entryMap ->
                readFlagToEntityById(entryMap.getKey(), entryMap.getValue()));
    }

    // update
    // delete

    //endregion

    //region ========================= SituationDataToEntity Methods =========================

    /**
     * Создает связь между данными ситуации и сущностью.
     *
     * @param dto Данные для создания связи.
     * @return Mono с DTO созданной связи.
     */
    protected Mono<ReadSituationDataToEntityDto> createSituationDataToEntity(CreateSituationDataToEntityDto dto) {
        return situationDataToEntityRepository.save(new SituationDataToEntity(
                        dto.situationDataId(),
                        dto.entityId(),
                        dto.DBEntityType()
                ))
                .onErrorMap(e -> new DBException("Ошибка при сохранении связки данные ситуации - сущность", e.getCause()))
                .map(savedSituationDataToEntity -> new ReadSituationDataToEntityDto(
                        savedSituationDataToEntity.getSituationDataId(),
                        savedSituationDataToEntity.getEntityId(),
                        savedSituationDataToEntity.getDBEntityType()));
    }

    /**
     * Создает несколько связей между данными ситуации и сущностями.
     *
     * @param dtos Список данных для создания связей.
     * @return Flux с DTO созданных связей.
     */
    protected Flux<ReadSituationDataToEntityDto> createSituationDataToEntity(List<CreateSituationDataToEntityDto> dtos) {
        return Flux.fromIterable(dtos)
                .flatMap(dto -> {
                    return createSituationDataToEntity(dto);
                })
                .onErrorMap(e -> new DBException("Ошибка при сохранении связки данные ситуации - сущность", e.getCause()));
    }

    /**
     * Читает связь между данными ситуации и сущностью по их идентификаторам.
     *
     * @param situationId Идентификатор данных ситуации.
     * @param entityId    Идентификатор сущности.
     * @return Mono с DTO найденной связи.
     */
    public Mono<ReadSituationDataToEntityDto> readSituationDataToEntityById(UUID situationId, UUID entityId) {
        return situationDataToEntityRepository.readSituationDataToEntityBySituationDataIdAndEntityId(situationId, entityId)
                .switchIfEmpty(Mono.error(new DBException("Связь данные ситуации - сущность не найдена по ID: " + "situationId " + situationId + " entityId " + "entityId")));
    }

    /**
     * Читает связи между данными ситуации и сущностями по их идентификаторам.
     *
     * @param situationDataToEntityMap Карта идентификаторов данных ситуации и сущностей.
     * @return Flux с DTO найденных связей.
     */
    public Flux<ReadSituationDataToEntityDto> readSituationDataToEntityById(Map<UUID, UUID> situationDataToEntityMap) {
        return Flux.fromIterable(situationDataToEntityMap.entrySet()).flatMap(entryMap ->
                readSituationDataToEntityById(entryMap.getKey(), entryMap.getValue()));
    }

    // update
    // delete

    //endregion

    //region ========================= LibraryDataToEntity Methods =========================

    /**
     * Создает связь между библиотечными данными и сущностью.
     *
     * @param dto Данные для создания связи.
     * @return Mono с DTO созданной связи.
     */
    protected Mono<ReadLibraryDataToEntityDto> createLibraryDataToEntity(CreateLibraryDataToEntityDto dto) {
        return libraryDataToEntityRepository.save(new LibraryDataToEntity(
                        dto.libraryDataId(),
                        dto.entityId(),
                        dto.DBEntityType()
                ))
                .onErrorMap(e -> new DBException("Ошибка при сохранении связки библиотечные данные - сущность", e.getCause()))
                .map(savedLibraryDataToEntity -> new ReadLibraryDataToEntityDto(
                        savedLibraryDataToEntity.getLibraryDataId(),
                        savedLibraryDataToEntity.getEntityId(),
                        savedLibraryDataToEntity.getDBEntityType()));
    }

    /**
     * Создает несколько связей между библиотечными данными и сущностями.
     *
     * @param dtos Список данных для создания связей.
     * @return Flux с DTO созданных связей.
     */
    protected Flux<ReadLibraryDataToEntityDto> createLibraryDataToEntity(List<CreateLibraryDataToEntityDto> dtos) {
        return Flux.fromIterable(dtos)
                .flatMap(this::createLibraryDataToEntity)
                .onErrorMap(e -> new DBException("Ошибка при сохранении связки библиотечные данные - сущность", e.getCause()));
    }

    /**
     * Читает связь между библиотечными данными и сущностью по их идентификаторам.
     *
     * @param libraryId Идентификатор библиотечных данных.
     * @param entityId  Идентификатор сущности.
     * @return Mono с DTO найденной связи.
     */
    public Mono<ReadLibraryDataToEntityDto> readLibraryDataToEntityById(UUID libraryId, UUID entityId) {
        return libraryDataToEntityRepository.readLibraryDataToEntityByLibraryDataIdAndEntityId(libraryId, entityId)
                .switchIfEmpty(Mono.error(new DBException("Связь библиотечные данные - сущность не найдена по ID: " + libraryId)));
    }

    /**
     * Читает связи между библиотечными данными и сущностями по их идентификаторам.
     *
     * @param libraryAndEntityMap Карта идентификаторов библиотечных данных и сущностей.
     * @return Flux с DTO найденных связей.
     */
    public Flux<ReadLibraryDataToEntityDto> readLibraryDataToEntityById(Map<UUID, UUID> libraryAndEntityMap) {
        return Flux.fromIterable(libraryAndEntityMap.entrySet()).flatMap(entryMap ->
                readLibraryDataToEntityById(entryMap.getKey(), entryMap.getValue()));
    }

    // update
    // delete

    //endregion

    //region ========================= Utilities Methods =========================

    public <T> Mono<List<?>> addManyToManyLink(UUID objectId, Class<T> objectClass, List<UUID> entityIds, DBEntityType DBEntityType) {
        if (entityIds == null || entityIds.isEmpty()) {
            return Mono.just(List.of());
        }
        if (objectClass.equals(LibraryData.class)) {
            List<CreateLibraryDataToEntityDto> dtos = entityIds.stream()
                    .map(entId -> new CreateLibraryDataToEntityDto(objectId, entId, DBEntityType))
                    .toList();
            return createLibraryDataToEntity(dtos)
                    .collectList()
                    .map(list -> (List<?>) list);
        } else if (objectClass.equals(Namespace.class)) {
            List<CreateNamespaceToEntityDto> dtos = entityIds.stream()
                    .map(entId -> new CreateNamespaceToEntityDto(objectId, entId, DBEntityType))
                    .toList();
            return createNamespaceToEntity(dtos)
                    .collectList()
                    .map(list -> (List<?>) list);
        } else if (objectClass.equals(Node.class)) {
            List<CreateNodeToEntityDto> dtos = entityIds.stream()
                    .map(entId -> new CreateNodeToEntityDto(objectId, entId, DBEntityType))
                    .toList();
            return createNodeToEntity(dtos)
                    .collectList()
                    .map(list -> (List<?>) list);
        } else if (objectClass.equals(Privilege.class)) {
            List<CreatePrivilegeToEntityDto> dtos = entityIds.stream()
                    .map(entId -> new CreatePrivilegeToEntityDto(objectId, entId, DBEntityType))
                    .toList();
            return createPrivilegeToEntity(dtos)
                    .collectList()
                    .map(list -> (List<?>) list);
        } else if (objectClass.equals(SituationData.class)) {
            List<CreateSituationDataToEntityDto> dtos = entityIds.stream()
                    .map(entId -> new CreateSituationDataToEntityDto(objectId, entId, DBEntityType))
                    .toList();
            return createSituationDataToEntity(dtos)
                    .collectList()
                    .map(list -> (List<?>) list);
        } else {
            return Mono.just(List.of());
        }
    }

    public Mono<ReadFlagToEntityDto> addFlagToEntityLink(UUID flagId, UUID entityId, Boolean value, DBEntityType DBEntityType) {
        return flagToEntityRepository.save(new FlagToEntity(flagId, entityId, value, DBEntityType))
                .map(flagToEntity -> new ReadFlagToEntityDto(flagId, entityId, value, DBEntityType));
    }

    //endregion
}