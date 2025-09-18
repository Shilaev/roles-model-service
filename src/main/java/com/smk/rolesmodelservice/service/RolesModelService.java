package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.configuration.PasswordEncoder;
import com.smk.rolesmodelservice.data.roles_model.*;
import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.CreateFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.ReadFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.CreateLibraryDataDto;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.ReadLibraryDataDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.UpdateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.CreateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.ReadNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.UpdateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.CreatePrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.CreateSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.ReadSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model.User.*;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.ReadNodeWithContentDto;
import com.smk.rolesmodelservice.exception_handling.exception.DBException;
import com.smk.rolesmodelservice.repository.roles_model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RolesModelService {
    //region ========================= Autowired components =========================

    @Value("${spring.expires_jwt_after_hours}")
    private int expiresAfter;
    private final NodeRepository nodeRepository;
    private final FlagRepository flagRepository;
    private final SituationDataRepository situationDataRepository;
    private final LibraryDataRepository libraryDataRepository;
    private final UserRepository userRepository;
    private final NamespaceRepository namespaceRepository;
    private final RolesModelLinkService rolesModelLinkService;
    private final PasswordEncoder passwordEncoder;
    private final PrivilegeRepository privilegeRepository;
    private final JwtMarshallerService jwtMarshallerService;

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
     * используя идентификатор родительской ноды и namespace. Путь генерируется после сохранения ноды, чтобы гарантировать,
     * что идентификатор ноды доступен. Возвращает объект Mono, содержащий информацию о созданной ноде.
     *
     * @param dto объект, содержащий данные для создания новой ноды, включая название, тип и идентификатор родителя.
     * @return Mono<ReadNodeDto> объект, представляющий созданную ноду с ее данными, включая сгенерированный путь.
     */
    public Mono<ReadNodeDto> createNode(CreateNodeDto dto) {
        // Генерируем ID заранее
        UUID newNodeId = UUID.randomUUID();

        // Генерируем путь перед созданием объекта
        return generateNodePath(newNodeId, dto.parentId(), dto.namespace())
                .flatMap(path -> {
                    // Создаём Node с уже готовым путём
                    Node nodeToSave = new Node(
                            newNodeId,
                            dto.title(),
                            dto.type(),
                            dto.parentId(),
                            path,
                            true
                    );

                    // Сохраняем сразу с готовым путём
                    return nodeRepository.save(nodeToSave)
                            .onErrorMap(e -> new DBException("Ошибка при сохранении Node", e.getCause()));
                })
                .flatMap(savedNode ->
                        rolesModelLinkService.addManyToManyLink(dto.namespace(), List.of(savedNode.getId()), Namespace.class)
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
     * Рекурсивно генерирует путь до ноды, включая namespace в начало.
     * <p>
     * Метод строит строку, представляющую путь от текущей ноды до корня дерева,
     * начиная с namespace и идентификатора родительской ноды. Если родительская нода не найдена,
     * выбрасывается исключение. Рекурсия продолжается, пока не будет достигнут корень дерева.
     * Путь всегда начинается с namespace (например: "namespace-id/root-id/child-id").
     *
     * @param currentNodeId идентификатор текущей ноды.
     * @param parentId      идентификатор родительской ноды.
     * @param namespace     идентификатор namespace, который добавляется в начало пути.
     * @return Mono<String> строка, представляющая путь от namespace до текущей ноды.
     */
    private Mono<String> generateNodePath(UUID currentNodeId, UUID parentId, UUID namespace) {
        if (parentId == null) {
            // Базовый случай: путь начинается с namespace + текущий ID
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
     * @param targetNodeId Куда положить
     * @param contentNodeId    Что положить
     * @return Mono<ReadNodeToEntityDto>
     */
    public Mono<ReadNodeWithContentDto> putNodeIntoNode(UUID targetNodeId, UUID contentNodeId) {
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
        }).map(readNodeDto -> new ReadNodeWithContentDto(readNodeDto.parentId(), readNodeDto.id()));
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
                    // 1) Сохраняем флаги с булевыми значениями
                    Mono<Map<UUID, Boolean>> flagMapsMono;
                    if (dto.userFlags() == null || dto.userFlags().isEmpty()) {
                        flagMapsMono = Mono.just(Collections.emptyMap());
                    } else {
                        flagMapsMono = Flux.fromIterable(dto.userFlags().entrySet())
                                .flatMap(entry -> rolesModelLinkService.addFlagToEntityLink(entry.getKey(),
                                        savedUser.getId(), entry.getValue()))
                                // Ждём завершения всех
                                .then(Mono.just(dto.userFlags()));
                    }

                    // 2) situationData
                    Mono<List<UUID>> situationDataIdsMono;
                    if (dto.situationData() == null || dto.situationData().isEmpty()) {
                        situationDataIdsMono = Mono.just(List.of());
                    } else {
                        situationDataIdsMono = getSituationDataById(dto.situationData())
                                .map(ReadSituationDataDto::id)
                                .collectList()
                                .flatMap(sdIds -> Flux.fromIterable(sdIds)
                                        .flatMap(sdId -> rolesModelLinkService.addManyToManyLink(sdId, List.of(savedUser.getId()), SituationData.class))
                                        .then(Mono.just(sdIds))
                                );
                    }

                    // 3) libraryData
                    Mono<List<UUID>> libraryDataIdsMono;
                    if (dto.libraryData() == null || dto.libraryData().isEmpty()) {
                        libraryDataIdsMono = Mono.just(List.of());
                    } else {
                        libraryDataIdsMono = getLibraryDataById(dto.libraryData())
                                .map(ReadLibraryDataDto::id)
                                .collectList()
                                .flatMap(ldIds -> Flux.fromIterable(ldIds)
                                        .flatMap(ldId -> rolesModelLinkService.addManyToManyLink(ldId, List.of(savedUser.getId()), LibraryData.class))
                                        .then(Mono.just(ldIds))
                                );
                    }

                    // 4) namespaces
                    Mono<List<UUID>> namespaceIdsMono;
                    if (dto.namespaces() == null || dto.namespaces().isEmpty()) {
                        namespaceIdsMono = Mono.just(List.of());
                    } else {
                        namespaceIdsMono = getNamespacesById(dto.namespaces())
                                .map(ReadNamespaceDto::id)
                                .collectList()
                                .flatMap(nsIds -> Flux.fromIterable(nsIds)
                                        .flatMap(nsId -> rolesModelLinkService.addManyToManyLink(nsId, List.of(savedUser.getId()), Namespace.class))
                                        .then(Mono.just(nsIds))
                                );
                    }

                    // 5) privileges
                    Mono<List<UUID>> privilegeIdsMono;
                    if (dto.privileges() == null || dto.privileges().isEmpty()) {
                        privilegeIdsMono = Mono.just(List.of());
                    } else {
                        privilegeIdsMono = getPrivilegesById(dto.privileges())
                                .map(ReadPrivilegeDto::id)
                                .collectList()
                                .flatMap(privIds -> Flux.fromIterable(privIds)
                                        .flatMap(privId -> rolesModelLinkService.addManyToManyLink(privId, List.of(savedUser.getId()), Privilege.class))
                                        .then(Mono.just(privIds))
                                );
                    }

                    // 6) nodes
                    Mono<List<UUID>> nodeIdsMono;
                    if (dto.nodes() == null || dto.nodes().isEmpty()) {
                        nodeIdsMono = Mono.just(List.of());
                    } else {
                        nodeIdsMono = getNodeById(dto.nodes())
                                .map(ReadNodeDto::id)
                                .collectList()
                                .flatMap(nIds -> Flux.fromIterable(nIds)
                                        .flatMap(nId -> rolesModelLinkService.addManyToManyLink(nId, List.of(savedUser.getId()), Node.class))
                                        .then(Mono.just(nIds))
                                );
                    }

                    // Объединяем все результаты и создаём ReadUserDto с полной информацией
                    return Mono.zip(flagMapsMono, situationDataIdsMono, libraryDataIdsMono, namespaceIdsMono, privilegeIdsMono, nodeIdsMono)
                            .map(tuple -> new ReadUserDto(
                                    savedUser.getId(),
                                    savedUser.getUsername(),
                                    savedUser.getPassword(),
                                    savedUser.getIsEnabled(),
                                    savedUser.getDisabledReason(),
                                    savedUser.getDisabledAt(),
                                    savedUser.getIsBlocked(),
                                    savedUser.getBlockedReason(),
                                    savedUser.getBlockedAt(),
                                    tuple.getT1(), // Map<UUID, Boolean> флаги
                                    tuple.getT2(), // situationDataIds
                                    tuple.getT3(), // libraryDataIds
                                    tuple.getT4(), // namespaceIds
                                    tuple.getT5(), // privilegeIds
                                    tuple.getT6()  // nodeIds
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
        return Mono.zip(userRepository.readUserOnlyById(id),
                        userRepository.readUserFlags(id).collectList()
                                .map(flags -> flags.stream()
                                        .collect(Collectors.toMap(
                                                ReadFlagToEntityDto::flagId,
                                                ReadFlagToEntityDto::booleanValue))),
                        userRepository.readSituationDataByUserId(id).collectList()
                                .map(list -> list.stream()
                                        .map(ReadSituationDataDto::id)
                                        .collect(Collectors.toList())),
                        userRepository.readLibraryDataByUserId(id).collectList()
                                .map(list -> list.stream()
                                        .map(ReadLibraryDataDto::id)
                                        .collect(Collectors.toList())),
                        userRepository.readNamespacesByUserId(id).collectList()
                                .map(list -> list.stream()
                                        .map(ReadNamespaceDto::id)
                                        .collect(Collectors.toList())),
                        userRepository.readPrivilegesByUserId(id).collectList()
                                .map(list -> list.stream()
                                        .map(ReadPrivilegeDto::id)
                                        .collect(Collectors.toList())),
                        userRepository.readNodesByUserId(id).collectList()
                                .map(list -> list.stream()
                                        .map(ReadNodeDto::id)
                                        .collect(Collectors.toList()))
                )
                .map(tuple -> {
                    return new ReadUserDto(
                            tuple.getT1().id(),
                            tuple.getT1().username(),
                            tuple.getT1().password(),
                            tuple.getT1().isEnabled(),
                            tuple.getT1().disabledReason(),
                            tuple.getT1().disabledAt(),
                            tuple.getT1().isBlocked(),
                            tuple.getT1().blockedReason(),
                            tuple.getT1().blockedAt(),
                            tuple.getT2(),
                            tuple.getT3(),
                            tuple.getT4(),
                            tuple.getT5(),
                            tuple.getT6(),
                            tuple.getT7()
                    );
                });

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

    /**
     * Аутентификация пользователя.
     *
     * @param authDto DTO с данными для аутентификации.
     * @return Mono<Void> с результатом аутентификации (успех или ошибка).
     */
    public Mono<String> authenticateUser(AuthenticateUserDto authDto) {
        return getUserOnlyByUsername(authDto.username())
                .flatMap(user -> {
                    boolean passwordMatches = passwordEncoder.matches(authDto.password(), user.password());
                    if (!passwordMatches) {
                        return Mono.error(new SecurityException("Неверное имя пользователя или пароль"));
                    }
                    // Получаем привилегии реактивно
                    return userRepository.readPrivilegesByUserId(user.id())
                            .map(privilege -> privilege.id())
                            .collectList()
                            .map(privilegeIds -> {
                                // Генерируем JWT уже внутри map
                                return jwtMarshallerService.serialize(new JwtDto(
                                        user.id(),
                                        user.username(),
                                        privilegeIds,
                                        authDto.namespaceName(),
                                        ZonedDateTime.now(),
                                        ZonedDateTime.now().plus(expiresAfter, ChronoUnit.HOURS)
                                ));
                            });
                });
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
        return privilegeRepository.save(new Privilege(
                        dto.title()
                )).onErrorMap(e -> new DBException("Ошибка при сохранении Privilege", e.getCause()))
                .map(savedPrivilege -> new ReadPrivilegeDto(
                        savedPrivilege.getId(),
                        savedPrivilege.getTitle()
                ));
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

    //endregion

    //region ========================= Flag Methods =========================

    /**
     * Создает новый флаг.
     *
     * @param dto DTO с данными для создания флага.
     * @return Mono с DTO созданного флага.
     */
    public Mono<ReadFlagDto> createFlag(CreateFlagDto dto) {
        return flagRepository.save(new Flag(
                        dto.title()
                )).onErrorMap(e -> new DBException("Ошибка при сохранении Flag", e.getCause()))
                .map(savedFlag -> new ReadFlagDto(
                        savedFlag.getId(),
                        savedFlag.getTitle()
                ));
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
                        dto.uuid()
                )).onErrorMap(e -> new DBException("Ошибка при сохранении SituationData", e.getCause()))
                .map(savedSituationData -> new ReadSituationDataDto(
                        savedSituationData.getId(),
                        savedSituationData.getTitle(),
                        savedSituationData.getVarcharValue(),
                        savedSituationData.getTextValue(),
                        savedSituationData.getIntValue(),
                        savedSituationData.getTimestampValue(),
                        savedSituationData.getFloatValue(),
                        savedSituationData.getUuid()
                ));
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
                        dto.data()
                )).onErrorMap(e -> new DBException("Ошибка при сохранении LibraryData", e.getCause()))
                .map(savedLibraryData -> new ReadLibraryDataDto(
                        savedLibraryData.getId(),
                        savedLibraryData.getTitle(),
                        savedLibraryData.getData()
                ));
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

    //endregion
}