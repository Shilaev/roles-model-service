package com.smk.rolesmodelservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.smk.rolesmodelservice.configuration.PasswordEncoder;
import com.smk.rolesmodelservice.data.DBEntityType;
import com.smk.rolesmodelservice.data.roles_model.*;
import com.smk.rolesmodelservice.dto.roles_model.Flag.CreateFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.ReadFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.UpdateFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.CreateLibraryDataDto;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.ReadLibraryDataDto;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.UpdateLibraryDataDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.LinkedEntities;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.UpdateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.CreateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.PullAllFromNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.ReadNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.UpdateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.CreatePrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.UpdatePrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.CreateSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.ReadSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.UpdateSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model.User.*;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NamespaceToEntity.CreateNamespaceToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.ReadNodeToEntityDto;
import com.smk.rolesmodelservice.exception_handling.exception.DBException;
import com.smk.rolesmodelservice.interfaces.authentication.AuthStrategyType;
import com.smk.rolesmodelservice.interfaces.authentication.AuthenticationStrategy;
import com.smk.rolesmodelservice.repository.roles_model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RolesModelService {
    //region ========================= Autowired components =========================

    private final NodeRepository nodeRepository;
    private final FlagRepository flagRepository;
    private final SituationDataRepository situationDataRepository;
    private final LibraryDataRepository libraryDataRepository;
    private final UserRepository userRepository;
    private final NamespaceRepository namespaceRepository;
    private final RolesModelLinkService rolesModelLinkService;
    private final PasswordEncoder passwordEncoder;
    private final PrivilegeRepository privilegeRepository;
    // автоматически заполняется Map<Имя бина, Реализации интерфейса>
    private final Map<String, AuthenticationStrategy> strategies;

    //endregion

    //region ========================= Namespace Methods =========================

    /**
     * Создает новый Namespace.
     *
     * @param dto DTO с данными для создания Namespace.
     * @return Mono с созданной Namespace.
     */
    public Mono<ReadNamespaceDto> createNamespace(CreateNamespaceDto dto) {
        return namespaceRepository.save(new Namespace(dto.title(), dto.description()))
                .onErrorMap(e -> new DBException("Ошибка при сохранении Namespace", e.getCause()))
                .map(savedNamespace -> new ReadNamespaceDto(
                        savedNamespace.getId(),
                        savedNamespace.getTitle(),
                        savedNamespace.getDescription()
                ));
    }

    /**
     * Создает несколько новых Namespaces.
     *
     * @param dtoList Список DTO для создания Namespaces.
     * @return Flux с созданными Namespaces.
     */
    public Flux<ReadNamespaceDto> createNamespace(List<CreateNamespaceDto> dtoList) {
        return Flux.fromIterable(dtoList)
                .flatMap(this::createNamespace)
                .onErrorMap(e -> new DBException("Ошибка при сохранении Namespaces", e.getCause()));
    }

    /**
     * Получить Namespace по ID.
     *
     * @param id UUID Namespace.
     * @return Mono с DTO Namespace.
     */
    public Mono<ReadNamespaceDto> getNamespaceById(UUID id) {
        return namespaceRepository.readNamespaceById(id)
                .switchIfEmpty(Mono.error(new DBException("Namespace не найден по ID: " + id)));
    }

    /**
     * Получить Namespace по Title.
     *
     * @param title Название Namespace.
     * @return Mono с DTO Namespace.
     */
    public Mono<ReadNamespaceDto> getNamespaceByTitle(String title) {
        return namespaceRepository.readNamespaceByTitle(title)
                .switchIfEmpty(Mono.error(new DBException("Namespace не найден по названию: " + title)));
    }

    /**
     * Получить несколько Namespaces по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO Namespaces.
     */
    public Flux<ReadNamespaceDto> getNamespacesById(List<UUID> ids) {
        return namespaceRepository.readNamespacesById(ids);
    }

    /**
     * Обновить существующий Namespace.
     *
     * @param updates DTO с обновлениями.
     * @return Mono с обновленным DTO Namespace.
     */
    public Mono<ReadNamespaceDto> updateNamespace(UpdateNamespaceDto updates) {
        return namespaceRepository.readNamespaceById(updates.id())
                .switchIfEmpty(Mono.error(new DBException("Namespace не найден по ID: " + updates.id())))
                .flatMap(existingNamespace -> {
                    // Определяем обновлённые поля, если они заданы и отличаются от текущих
                    String updatedTitle =
                            (updates.title() != null && !updates.title().isBlank() && !updates.title().equals(existingNamespace.title()))
                                    ? updates.title()
                                    : existingNamespace.title();

                    String updatedDescription =
                            (updates.description() != null && !updates.description().isBlank() && !updates.description().equals(existingNamespace.description()))
                                    ? updates.description()
                                    : existingNamespace.description();

                    Namespace updatedNamespace = new Namespace(updates.id(), updatedTitle, updatedDescription);
                    return namespaceRepository.save(updatedNamespace);
                })
                .map(ns -> new ReadNamespaceDto(ns.getId(), ns.getTitle(), ns.getDescription()));
    }

    //endregion

    //region ========================= Node Methods =========================

    /**
     * Создает новую ноду и генерирует путь для нее в виде строки.
     * <p>
     * Этот метод сохраняет новую ноду в репозитории и формирует путь от текущей ноды до корня дерева,
     * используя идентификатор родительской ноды и namespaceId. Путь генерируется после сохранения ноды, чтобы гарантировать,
     * что идентификатор ноды доступен. Возвращает объект Mono, содержащий информацию о созданной ноде.
     *
     * @param dto объект, содержащий данные для создания новой ноды, включая название, тип и идентификатор родителя.
     * @return Mono<ReadNodeDto> объект, представляющий созданную ноду с ее данными, включая сгенерированный путь.
     */
    public Mono<ReadNodeDto> createNode(CreateNodeDto dto) {
        // Генерируем ID заранее
        UUID newNodeId = UUID.randomUUID();

        // Генерируем путь перед созданием объекта
        return generateNodePath(newNodeId, dto.parentId(), dto.namespaceId())
                .flatMap(path -> {
                    // Создаём Node с уже готовым путём
                    Node nodeToSave = new Node(
                            newNodeId,
                            dto.title(),
                            dto.type(),
                            dto.parentId(),
                            path,
                            true,
                            dto.namespaceId()
                    );

                    // Сохраняем сразу с готовым путём
                    return nodeRepository.save(nodeToSave)
                            .onErrorMap(e -> new DBException("Ошибка при сохранении Node", e.getCause()));
                })
                .flatMap(savedNode ->
                        rolesModelLinkService.addManyToManyLink(
                                        dto.namespaceId(),
                                        Namespace.class,
                                        List.of(savedNode.getId()),
                                        DBEntityType.User)
                                .thenReturn(savedNode)
                )
                .map(savedNode -> new ReadNodeDto(
                        savedNode.getId(),
                        savedNode.getTitle(),
                        savedNode.getType(),
                        savedNode.getParentId(),
                        savedNode.getPath()
                ));
    }

    /**
     * Рекурсивно генерирует путь до ноды, включая namespaceId в начало.
     * <p>
     * Метод строит строку, представляющую путь от текущей ноды до корня дерева,
     * начиная с namespaceId и идентификатора родительской ноды. Если родительская нода не найдена,
     * выбрасывается исключение. Рекурсия продолжается, пока не будет достигнут корень дерева.
     * Путь всегда начинается с namespaceId (например: "namespaceId-id/root-id/child-id").
     *
     * @param currentNodeId идентификатор текущей ноды.
     * @param parentId      идентификатор родительской ноды.
     * @param namespace     идентификатор namespaceId, который добавляется в начало пути.
     * @return Mono<String> строка, представляющая путь от namespaceId до текущей ноды.
     */
    private Mono<String> generateNodePath(UUID currentNodeId, UUID parentId, UUID namespace) {
        if (parentId == null) {
            // Базовый случай: путь начинается с namespaceId + текущий ID
            return Mono.just(namespace.toString() + "/" + currentNodeId.toString());
        }

        return nodeRepository.readNodeById(parentId)
                .switchIfEmpty(Mono.error(new DBException("Родительская нода не найдена по ID: " + parentId)))
                .flatMap(parentNode ->
                        generateNodePath(parentNode.id(), parentNode.parentId(), namespace)
                                .map(parentPath -> parentPath + "/" + currentNodeId.toString())
                );
    }

    /**
     * Обновляет существующую ноду по ID.
     *
     * @param dto DTO с обновлениями ноды.
     * @return Mono с DTO обновленной ноды.
     */
    public Mono<ReadNodeDto> updateNode(UpdateNodeDto dto) {
        return getNodeById(dto.id())
                .switchIfEmpty(Mono.error(new DBException("Нода не найдена по ID: " + dto.id())))
                .flatMap(originalNode -> {
                    Node updatedNode = new Node();
                    updatedNode.setId(dto.id());
                    updatedNode.setTitle(dto.title() != null ? dto.title() : originalNode.title());
                    updatedNode.setType(dto.type() != null ? dto.type() : originalNode.type());
                    updatedNode.setParentId(dto.parentId() != null ? dto.parentId() : originalNode.parentId());
                    updatedNode.setPath(null); // путь будет обновлен ниже

                    return nodeRepository.save(updatedNode)
                            .onErrorMap(e -> new DBException("Ошибка при сохранении обновленной ноды", e.getCause()));
                })
                .flatMap(savedNode ->
                        rolesModelLinkService.getNamespaceToEntityByEntityId(dto.id()).flatMap(
                                namespaceToEntity ->
                                        generateNodePath(savedNode.getId(), savedNode.getParentId(),
                                                namespaceToEntity.namespaceId())
                        ).flatMap(path -> {
                            savedNode.setPath(path);
                            return nodeRepository.save(savedNode);
                        })
                )
                .map(updatedNode -> new ReadNodeDto(
                        updatedNode.getId(),
                        updatedNode.getTitle(),
                        updatedNode.getType(),
                        updatedNode.getParentId(),
                        updatedNode.getPath()
                ));
    }

    /**
     * Получить Ноду по ID.
     *
     * @param id UUID ноды.
     * @return Mono с DTO ноды.
     */
    public Mono<ReadNodeDto> getNodeById(UUID id) {
        return nodeRepository.readNodeById(id)
                .switchIfEmpty(Mono.error(new DBException("Нода не найдена по ID: " + id)));
    }

    public Mono<List<UUID>> getNodePrivilegesById(UUID id) {
        return rolesModelLinkService.getAllEntitiesIdsFromNode(id)
                .map(PullAllFromNodeDto::privileges);
    }

    /**
     * Получить Список Нод по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO Нод.
     */
    public Flux<ReadNodeDto> getNodeById(List<UUID> ids) {
        return nodeRepository.readNodeById(ids);
    }

    /**
     * Получить Ноду по Path.
     *
     * @param path Строка пути.
     * @return Mono с DTO ноды.
     */
    public Mono<ReadNodeDto> getNodeByPath(String path) {
        return nodeRepository.readNodeByPath(path);
    }

    /**
     * Кладет ноду в другую ноду.
     * (Добавляет к subNode родительскую ноду targetNode)
     *
     * @param targetNodeId  Куда положить
     * @param contentNodeId Что положить
     * @return Mono<ReadNodeToEntityDto>
     */
    public Mono<ReadNodeToEntityDto> putNodeIntoNode(UUID targetNodeId, UUID contentNodeId) {
        Mono<ReadNodeDto> subNode = getNodeById(contentNodeId);
        return subNode.flatMap(readNodeDto -> {
            // Если у subNode уже есть parentId, то нужно предупредить, что
            // contentNodeId "переместится из одной коробочки в другую"
            return updateNode(new UpdateNodeDto(
                    readNodeDto.id(),
                    readNodeDto.title(),
                    readNodeDto.type(),
                    targetNodeId // subNode получает parentId
            ));
        }).map(readNodeDto -> new ReadNodeToEntityDto(readNodeDto.parentId(), readNodeDto.id(), DBEntityType.Node));
    }

    //endregion

    //region ========================= User Methods =========================

    /**
     * Создает нового User.
     *
     * @param dto DTO с данными для создания пользователя.
     * @return Mono с DTO созданного пользователя.
     */
    public Mono<ReadUserDto> createUser(CreateUserDto dto) {
        return userRepository.save(new User(
                        dto.username(),
                        dto.password() == null ? null : passwordEncoder.encode(dto.password()),
                        dto.isEnabled(),
                        dto.isEnabled() ? null : dto.disabledReason(),
                        dto.isEnabled() ? null : dto.disabledAt(),
                        dto.isBlocked(),
                        dto.isBlocked() ? dto.blockedReason() : null,
                        dto.isBlocked() ? dto.blockedAt() : null
                ))
                .flatMap(savedUser -> {
                    // Обрабатываем каждый NamespaceWithContentDto
                    return Flux.fromIterable(dto.linkedEntities())
                            .flatMap(linkedEntities -> {
                                // 1) Создаём связь namespaceId с пользователем
                                Mono<List<?>> linkNamespaceMono = rolesModelLinkService.addManyToManyLink(
                                        linkedEntities.namespaceId(),
                                        Namespace.class,
                                        List.of(savedUser.getId()),
                                        DBEntityType.User
                                );

                                // 2) userFlags: сохраняем флаги с булевыми значениями для этого namespaceId
                                Mono<Map<UUID, Boolean>> flagMapsMono;
                                if (linkedEntities.userFlags() == null || linkedEntities.userFlags().isEmpty()) {
                                    flagMapsMono = Mono.just(Collections.emptyMap());
                                } else {
                                    flagMapsMono = Flux.fromIterable(linkedEntities.userFlags().entrySet())
                                            .flatMap(entry -> rolesModelLinkService.addFlagToEntityLink(
                                                    entry.getKey(),
                                                    savedUser.getId(),
                                                    entry.getValue(),
                                                    DBEntityType.User
                                            ))
                                            .then(Mono.just(linkedEntities.userFlags()));
                                }

                                // 3) situationData: получаем IDs и создаём связи
                                Mono<List<UUID>> situationDataIdsMono;
                                if (linkedEntities.situationData() == null || linkedEntities.situationData().isEmpty()) {
                                    situationDataIdsMono = Mono.just(List.of());
                                } else {
                                    situationDataIdsMono = getSituationDataById(linkedEntities.situationData())
                                            .map(ReadSituationDataDto::id)
                                            .collectList()
                                            .flatMap(sdIds -> Flux.fromIterable(sdIds)
                                                    .flatMap(sdId -> rolesModelLinkService.addManyToManyLink(
                                                            sdId,
                                                            SituationData.class,
                                                            List.of(savedUser.getId()),
                                                            DBEntityType.User
                                                    ))
                                                    .then(Mono.just(sdIds))
                                            );
                                }

                                // 4) libraryData: аналогично
                                Mono<List<UUID>> libraryDataIdsMono;
                                if (linkedEntities.libraryData() == null || linkedEntities.libraryData().isEmpty()) {
                                    libraryDataIdsMono = Mono.just(List.of());
                                } else {
                                    libraryDataIdsMono = getLibraryDataById(linkedEntities.libraryData())
                                            .map(ReadLibraryDataDto::id)
                                            .collectList()
                                            .flatMap(ldIds -> Flux.fromIterable(ldIds)
                                                    .flatMap(ldId -> rolesModelLinkService.addManyToManyLink(
                                                            ldId,
                                                            LibraryData.class,
                                                            List.of(savedUser.getId()),
                                                            DBEntityType.User
                                                    ))
                                                    .then(Mono.just(ldIds))
                                            );
                                }

                                // 5) privileges: аналогично
                                Mono<List<UUID>> privilegeIdsMono;
                                if (linkedEntities.privileges() == null || linkedEntities.privileges().isEmpty()) {
                                    privilegeIdsMono = Mono.just(List.of());
                                } else {
                                    privilegeIdsMono = getPrivilegesById(linkedEntities.privileges())
                                            .map(ReadPrivilegeDto::id)
                                            .collectList()
                                            .flatMap(privIds -> Flux.fromIterable(privIds)
                                                    .flatMap(privId -> rolesModelLinkService.addManyToManyLink(
                                                            privId,
                                                            Privilege.class,
                                                            List.of(savedUser.getId()),
                                                            DBEntityType.User
                                                    ))
                                                    .then(Mono.just(privIds))
                                            );
                                }

                                // 6) nodes: аналогично
                                Mono<List<UUID>> nodeIdsMono;
                                if (linkedEntities.nodes() == null || linkedEntities.nodes().isEmpty()) {
                                    nodeIdsMono = Mono.just(List.of());
                                } else {
                                    nodeIdsMono = getNodeById(linkedEntities.nodes())
                                            .map(ReadNodeDto::id)
                                            .collectList()
                                            .flatMap(nIds -> Flux.fromIterable(nIds)
                                                    .flatMap(nId -> rolesModelLinkService.addManyToManyLink(
                                                            nId,
                                                            Node.class,
                                                            List.of(savedUser.getId()),
                                                            DBEntityType.User
                                                    ))
                                                    .then(Mono.just(nIds))
                                            );
                                }

                                // Объединяем всё для этого namespaceId и возвращаем NamespaceWithContentDto с IDs
                                return Mono.zip(
                                                linkNamespaceMono.then(Mono.just(true)),
                                                flagMapsMono,
                                                situationDataIdsMono,
                                                libraryDataIdsMono,
                                                privilegeIdsMono,
                                                nodeIdsMono
                                        )
                                        .map(tuple -> new LinkedEntities(
                                                linkedEntities.namespaceId(),
                                                tuple.getT2(),
                                                tuple.getT3(),
                                                tuple.getT4(),
                                                tuple.getT5(),
                                                tuple.getT6()
                                        ));
                            })
                            .collectList()
                            .map(namespaceWithContentDtos -> new ReadUserDto(
                                    savedUser.getId(),
                                    savedUser.getUsername(),
                                    savedUser.getPassword(),
                                    savedUser.getIsEnabled(),
                                    savedUser.getDisabledReason(),
                                    savedUser.getDisabledAt(),
                                    savedUser.getIsBlocked(),
                                    savedUser.getBlockedReason(),
                                    savedUser.getBlockedAt(),
                                    namespaceWithContentDtos
                            ));
                })
                .onErrorMap(e -> new DBException("Ошибка при сохранении пользователя", e.getCause()));
    }

    /**
     * Создает несколько Users.
     *
     * @param dtoList Список DTO для создания пользователей.
     * @return Flux с DTO созданных пользователей.
     */
    public Flux<ReadUserDto> createUser(List<CreateUserDto> dtoList) {
        return Flux.fromIterable(dtoList)
                .flatMap(this::createUser)
                .onErrorMap(e -> new DBException("Ошибка при сохранении пользователей", e.getCause()));
    }

    /**
     * Получить пользователя по ID.
     *
     * @param id UUID пользователя.
     * @return Mono с DTO пользователя.
     */
    public Mono<ReadUserOnlyDto> getUserOnlyById(UUID id) {
        return userRepository.readUserOnlyById(id)
                .switchIfEmpty(Mono.error(new DBException("Пользователь не найден по ID: " + id)));
    }

    public Mono<ReadUserDto> getUserById(UUID id) {
        return userRepository.readUserOnlyById(id)
                .flatMap(user ->
                        userRepository.readNamespacesByUserId(id).collectList()
                                .flatMap(namespaces ->
                                        Flux.fromIterable(namespaces)
                                                .flatMap(namespaceDto -> {
                                                    // Получаем контент для этого namespaceId
                                                    Mono<Map<UUID, Boolean>> flagsMono = userRepository.readUserFlags(id).collectList()
                                                            .map(flags -> flags.stream()
                                                                    .collect(Collectors.toMap(
                                                                            ReadFlagToEntityDto::flagId,
                                                                            ReadFlagToEntityDto::booleanValue)));

                                                    Mono<List<UUID>> situationDataIdsMono = userRepository.readSituationDataByUserId(id).collectList()
                                                            .map(list -> list.stream()
                                                                    .map(ReadSituationDataDto::id)
                                                                    .collect(Collectors.toList()));

                                                    Mono<List<UUID>> libraryDataIdsMono = userRepository.readLibraryDataByUserId(id)
                                                            .collectList()
                                                            .map(list -> list.stream()
                                                                    .map(ReadLibraryDataDto::id)
                                                                    .collect(Collectors.toList()));

                                                    Mono<List<UUID>> privilegeIdsMono =
                                                            user.useNodePrivileges()? userRepository.readUserAndNodePrivilegesByUserId()
                                                            userRepository.readPrivilegesByUserId(id)
                                                            .collectList()
                                                            .map(list -> list.stream()
                                                                    .map(ReadPrivilegeDto::id)
                                                                    .collect(Collectors.toList()));

                                                    Mono<List<UUID>> nodeIdsMono = userRepository.readNodesByUserId(id)
                                                            .collectList()
                                                            .map(list -> list.stream()
                                                                    .map(ReadNodeDto::id)
                                                                    .collect(Collectors.toList()));

                                                    // Собираем контент для этого namespaceId в DTO
                                                    return Mono.zip(flagsMono, situationDataIdsMono, libraryDataIdsMono, privilegeIdsMono, nodeIdsMono)
                                                            .map(tuple -> new LinkedEntities(
                                                                    namespaceDto.id(),
                                                                    tuple.getT1(),  // flags
                                                                    tuple.getT2(),  // situationDataIds
                                                                    tuple.getT3(),  // libraryDataIds
                                                                    tuple.getT4(),  // privilegeIds
                                                                    tuple.getT5()   // nodeIds
                                                            ));
                                                })
                                                .collectList()  // Собираем список NamespaceWithContentDto
                                                .map(namespacesWithContent -> new ReadUserDto(
                                                        user.id(),
                                                        user.username(),
                                                        user.password(),
                                                        user.isEnabled(),
                                                        user.disabledReason(),
                                                        user.disabledAt(),
                                                        user.isBlocked(),
                                                        user.blockedReason(),
                                                        user.blockedAt(),
                                                        user.useNodePrivileges(),
                                                        namespacesWithContent  // Список с контентом по namespaces
                                                ))
                                )
                );
    }

    public Mono<ReadUserWithFlagDto> getUserWithFlagById(UUID id) {
        return Mono.zip(userRepository.readUserOnlyById(id), userRepository.readUserFlags(id).collectList())
                .map(tuple -> {
                    ReadUserOnlyDto user = tuple.getT1();
                    List<ReadFlagToEntityDto> flags = tuple.getT2();

                    return new ReadUserWithFlagDto(
                            user.id(),
                            user.username(),
                            user.password(),
                            user.isEnabled(),
                            user.disabledReason(),
                            user.disabledAt(),
                            user.isBlocked(),
                            user.blockedReason(),
                            user.blockedAt(),
                            flags.stream().collect(Collectors.toMap(
                                    ReadFlagToEntityDto::flagId,
                                    ReadFlagToEntityDto::booleanValue)
                            )
                    );
                });
    }

    /**
     * Получить пользователя по Username.
     *
     * @param username Имя пользователя.
     * @return Mono с DTO пользователя.
     */
    public Mono<ReadUserOnlyDto> getUserOnlyByUsername(String username) {
        return userRepository.readUserOnlyByUsername(username)
                .switchIfEmpty(Mono.error(new DBException("Пользователь не найден по имени: " + username)));
    }

    public Mono<ReadUserOnlyDto> updateUser(UpdateOnlyUserDto dto) {
        return userRepository.save(new User(
                dto.id(),
                dto.username(),
                dto.password() == null ? null : passwordEncoder.encode(dto.password()),
                dto.isEnabled(),
                dto.isEnabled() ? null : dto.disabledReason(),
                dto.isEnabled() ? null : dto.disabledAt(),
                dto.isBlocked(),
                dto.isBlocked() ? dto.blockedReason() : null,
                dto.isBlocked() ? dto.blockedAt() : null
        )).map(savedUser -> new ReadUserOnlyDto(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getPassword(),
                savedUser.getIsEnabled(),
                savedUser.getDisabledReason(),
                savedUser.getDisabledAt(),
                savedUser.getIsBlocked(),
                savedUser.getBlockedReason(),
                savedUser.getBlockedAt()
        )).onErrorMap(e -> new DBException("Ошибка при сохранении пользователя", e.getCause()));
    }

    /**
     * Аутентификация пользователя.
     *
     * @param authDto DTO с данными для аутентификации.
     * @return Mono<Void> с результатом аутентификации (успех или ошибка).
     */
    public Mono<String> authenticateUser(AuthenticationDto authDto) {
        AuthenticationStrategy authStrategy = switch (authDto.strategy()) {
            case AuthStrategyType.USERNAME_PASSWORD -> strategies.get("usernamePasswordAuthenticationStrategy");
            case AuthStrategyType.USERNAME_EXTERNAL_SERVICE ->
                    strategies.get("usernameExternalServiceAuthenticationStrategy");
            case AuthStrategyType.EXTERNAL_SERVICE -> strategies.get("externalServiceAuthenticationStrategy");
        };
        return authStrategy.authenticate(authDto);
    }

    //endregion

    //region ========================= Privileges Methods =========================

    /**
     * Создает новую привилегию.
     *
     * @param dto DTO с данными для создания привилегии.
     * @return Mono с DTO созданной привилегии.
     */
    public Mono<ReadPrivilegeDto> createPrivilege(CreatePrivilegeDto dto) {
        return privilegeRepository.save(new Privilege(dto.title(), dto.namespaceId()))
                .flatMap(savedPrivilege ->
                        rolesModelLinkService.createNamespaceToEntity(new CreateNamespaceToEntityDto(
                                        dto.namespaceId(), savedPrivilege.getId(), DBEntityType.Privilege
                                ))
                                .thenReturn(new ReadPrivilegeDto(
                                        savedPrivilege.getId(),
                                        savedPrivilege.getTitle(),
                                        dto.namespaceId()
                                ))
                )
                .onErrorMap(e -> new DBException("Ошибка при сохранении Privilege", e.getCause()));
    }

    /**
     * Получить привилегию по ID.
     *
     * @param id UUID.
     * @return Flux с DTO привилегий.
     */
    public Mono<ReadPrivilegeDto> getPrivilegesById(UUID id) {
        return privilegeRepository.readPrivilegeById(id);
    }

    /**
     * Получить привилегии по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO привилегий.
     */
    public Flux<ReadPrivilegeDto> getPrivilegesById(List<UUID> ids) {
        return privilegeRepository.readPrivilegesById(ids);
    }

    /**
     * Получить привилегии по title.
     *
     * @param title наименование привилегии.
     * @return Mono с DTO привилегией.
     */
    public Mono<ReadPrivilegeDto> getPrivilegesByTitle(String title) {
        return privilegeRepository.readPrivilegeByTitle(title);
    }

    public Mono<ReadPrivilegeDto> updatePrivilege(UpdatePrivilegeDto updates) {
        return privilegeRepository.readPrivilegeById(updates.id())
                .switchIfEmpty(Mono.error(new DBException("Privilege не найдет по ID: " + updates.id())))
                .flatMap(existingPrivilege -> {
                    String updatedTitle =
                            (updates.title() != null && !updates.title().isBlank() && !updates.title().equals(existingPrivilege.title()))
                                    ? updates.title()
                                    : existingPrivilege.title();
                    Privilege updatedPrivilege = new Privilege(updates.id(), updatedTitle, existingPrivilege.namespaceId());
                    return privilegeRepository.save(updatedPrivilege);
                })
                .map(p -> new ReadPrivilegeDto(p.getId(), p.getTitle(), p.getNamespaceId()));
    }

    //endregion

    //region ========================= Flag Methods =========================

    /**
     * Создает новый флаг.
     *
     * @param dto DTO с данными для создания флага.
     * @return Mono с DTO созданного флага.
     */
    public Mono<ReadFlagDto> createFlag(CreateFlagDto dto) {
        return flagRepository.save(new Flag(dto.title(), dto.namespaceId()))
                .flatMap(savedFlag ->
                        rolesModelLinkService.createNamespaceToEntity(new CreateNamespaceToEntityDto(
                                        dto.namespaceId(), savedFlag.getId(), DBEntityType.Flag
                                ))
                                .thenReturn(new ReadFlagDto(
                                        savedFlag.getId(),
                                        savedFlag.getTitle(),
                                        dto.namespaceId()
                                ))
                )
                .onErrorMap(e -> new DBException("Ошибка при сохранении Flag", e.getCause()));
    }

    /**
     * Получить флаг по ID.
     *
     * @param id UUID флага.
     * @return Mono с DTO флага.
     */
    public Mono<ReadFlagDto> getFlagById(UUID id) {
        return flagRepository.readFlagById(id)
                .switchIfEmpty(Mono.error(new DBException("Флаг не найден по ID: " + id)));
    }

    /**
     * Получить флаги по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO флагов.
     */
    public Flux<ReadFlagDto> getFlagById(List<UUID> ids) {
        return flagRepository.readFlagsById(ids).switchIfEmpty(Mono.error(new DBException("Данные не найдены по ID: " + ids)));
    }

    public Mono<ReadFlagDto> updateFlag(UpdateFlagDto updates) {
        return flagRepository.readFlagById(updates.id())
                .switchIfEmpty(Mono.error(new DBException("Flag не найден по ID: " + updates.id())))
                .flatMap(existingFlag -> {
                    String updatedTitle =
                            (updates.title() != null && !updates.title().isBlank() && !updates.title().equals(existingFlag.title()))
                                    ? updates.title()
                                    : existingFlag.title();
                    Flag updatedFlag = new Flag(updates.id(), updatedTitle, existingFlag.namespaceId());
                    return flagRepository.save(updatedFlag);
                })
                .map(f -> new ReadFlagDto(f.getId(), f.getTitle(), f.getNamespaceId()));
    }

    //endregion

    //region ========================= SituationData Methods =========================

    /**
     * Создает новые данные ситуации.
     *
     * @param dto DTO с данными для создания SituationData.
     * @return Mono с DTO созданных данных ситуации.
     */
    public Mono<ReadSituationDataDto> createSituationData(CreateSituationDataDto dto) {
        return situationDataRepository.save(new SituationData(
                dto.title(),
                dto.varcharValue(),
                dto.textValue(),
                dto.intValue(),
                dto.timestampValue(),
                dto.floatValue(),
                dto.uuidValue(),
                dto.namespaceId()
        )).flatMap(savedSituationData ->
                rolesModelLinkService.createNamespaceToEntity(new CreateNamespaceToEntityDto(
                                dto.namespaceId(), savedSituationData.getId(), DBEntityType.SituationData
                        ))
                        .thenReturn(new ReadSituationDataDto(
                                savedSituationData.getId(),
                                savedSituationData.getTitle(),
                                savedSituationData.getVarcharValue(),
                                savedSituationData.getTextValue(),
                                savedSituationData.getIntValue(),
                                savedSituationData.getTimestampValue(),
                                savedSituationData.getFloatValue(),
                                savedSituationData.getUuidValue(),
                                dto.namespaceId()
                        ))
        ).onErrorMap(e -> new DBException("Ошибка при сохранении SituationData", e.getCause()));
    }

    /**
     * Получить данные ситуации по ID.
     *
     * @param id UUID данных ситуации.
     * @return Mono с DTO данных ситуации.
     */
    public Mono<ReadSituationDataDto> getSituationDataById(UUID id) {
        return situationDataRepository.readSituationDataById(id)
                .switchIfEmpty(Mono.error(new DBException("Данные не найдены по ID: " + id)));
    }

    /**
     * Получить данные ситуации по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO данных ситуации.
     */
    public Flux<ReadSituationDataDto> getSituationDataById(List<UUID> ids) {
        return situationDataRepository.readAllSituationDataById(ids);
    }

    public Mono<ReadSituationDataDto> updateSituationData(UpdateSituationDataDto dto) {
        return situationDataRepository.save(new SituationData(
                dto.id(),
                dto.title(),
                dto.varcharValue(),
                dto.textValue(),
                dto.intValue(),
                dto.timestampValue(),
                dto.floatValue(),
                dto.uuidValue(),
                dto.namespaceId()
        )).flatMap(savedSituationData ->
                rolesModelLinkService.createNamespaceToEntity(new CreateNamespaceToEntityDto(
                                dto.namespaceId(), savedSituationData.getId(), DBEntityType.SituationData
                        ))
                        .thenReturn(new ReadSituationDataDto(
                                savedSituationData.getId(),
                                savedSituationData.getTitle(),
                                savedSituationData.getVarcharValue(),
                                savedSituationData.getTextValue(),
                                savedSituationData.getIntValue(),
                                savedSituationData.getTimestampValue(),
                                savedSituationData.getFloatValue(),
                                savedSituationData.getUuidValue(),
                                dto.namespaceId()
                        ))
        ).onErrorMap(e -> new DBException("Ошибка при сохранении SituationData", e.getCause()));
    }

    //endregion

    //region ========================= LibraryData Methods =========================

    /**
     * Создает новые библиотечные данные.
     *
     * @param dto DTO с данными для создания LibraryData.
     * @return Mono с DTO созданных библиотечных данных.
     */
    public Mono<ReadLibraryDataDto> createLibraryData(CreateLibraryDataDto dto) {
        return libraryDataRepository.save(new LibraryData(
                        dto.title(),
                        dto.data(),
                        dto.namespaceId()
                )).flatMap(savedLibraryData ->
                        rolesModelLinkService.createNamespaceToEntity(new CreateNamespaceToEntityDto(
                                        dto.namespaceId(), savedLibraryData.getId(), DBEntityType.LibraryData
                                ))
                                .thenReturn(new ReadLibraryDataDto(
                                        savedLibraryData.getId(),
                                        savedLibraryData.getTitle(),
                                        savedLibraryData.getData(),
                                        dto.namespaceId()
                                ))
                )
                .onErrorMap(e -> new DBException("Ошибка при сохранении LibraryData", e.getCause()));
    }

    /**
     * Получить библиотечные данные по ID.
     *
     * @param id UUID библиотечных данных.
     * @return Mono с DTO библиотечных данных.
     */
    public Mono<ReadLibraryDataDto> getLibraryDataById(UUID id) {
        return libraryDataRepository.readLibraryDataById(id)
                .switchIfEmpty(Mono.error(new DBException("Библиотечные данные не найдены по ID: " + id)));
    }

    /**
     * Получить библиотечные данные по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO библиотечных данных.
     */
    public Flux<ReadLibraryDataDto> getLibraryDataById(List<UUID> ids) {
        return libraryDataRepository.readLibraryDataById(ids);
    }

    public Mono<ReadLibraryDataDto> updateLibraryData(UpdateLibraryDataDto updates) {
        return libraryDataRepository.readLibraryDataById(updates.id())
                .switchIfEmpty(Mono.error(new DBException("LibraryData не найден по ID: " + updates.id())))
                .flatMap(existingLibraryData -> {
                    String updatedTitle =
                            (updates.title() != null && !updates.title().isBlank() && !updates.title().equals(existingLibraryData.title()))
                                    ? updates.title()
                                    : existingLibraryData.title();
                    JsonNode updatedData =
                            (updates.data() != null && !updates.data().isEmpty() && !updates.data().toString().trim().equalsIgnoreCase(existingLibraryData.title().trim()))
                                    ? updates.data()
                                    : existingLibraryData.data();

                    LibraryData updatedLibraryData = new LibraryData(updates.id(), updatedTitle, updatedData,
                            existingLibraryData.namespaceId());
                    return libraryDataRepository.save(updatedLibraryData);
                })
                .map(ld -> new ReadLibraryDataDto(ld.getId(), ld.getTitle(), ld.getData(), ld.getNamespaceId()));
    }

    //endregion
}