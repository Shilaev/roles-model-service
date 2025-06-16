package com.smk.rolesmodelservice.service;

import com.smk.rolesmodelservice.data.roles_model.*;
import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.ReadFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.ReadLibraryDataDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.UpdateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.ReadNodesDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegesDto;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.ReadSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model.User.AuthenticateUserDto;
import com.smk.rolesmodelservice.dto.roles_model.User.CreateUserDto;
import com.smk.rolesmodelservice.dto.roles_model.User.ReadUserDto;
import com.smk.rolesmodelservice.exception_handling.exception.DBException;
import com.smk.rolesmodelservice.repository.roles_model.*;
import com.smk.rolesmodelservice.repository.roles_model_link.PrivilegeToEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RolesModelService {
    private final NodeRepository nodeRepository;
    //region ========================= Autowired components =========================

    @Value("${spring.expires_jwt_after_hours}")
    private int expiresAfter;
    private final FlagRepository flagRepository;
    private final SituationDataRepository situationDataRepository;
    private final LibraryDataRepository libraryDataRepository;
    private final UserRepository userRepository;
    private final NamespaceRepository namespaceRepository;
    private final RolesModelLinkService rolesModelLinkService;
    private final PasswordEncoder passwordEncoder;
    private final PrivilegeRepository privilegeRepository;
    private final PrivilegeToEntityRepository privilegeToEntityRepository;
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
                .onErrorMap(e -> new DBException("Ошибка при сохранении Namespace"))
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
    public Flux<ReadNamespaceDto> createNamespaces(List<CreateNamespaceDto> dtoList) {
        return Flux.fromIterable(dtoList)
                .flatMap(this::createNamespace)
                .onErrorMap(e -> new DBException("Ошибка при сохранении Namespaces"));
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
    public Flux<ReadNamespaceDto> getNamespacesByIds(List<UUID> ids) {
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
                        passwordEncoder.encode(dto.password()),
                        dto.isEnabled(),
                        dto.disabledReason(),
                        dto.disabledAt(),
                        dto.isBlocked(),
                        dto.blockedReason(),
                        dto.blockedAt()
                )).flatMap(savedUser -> {
                    // Получаем все связанные данные по пользователю асинхронно
                    Mono<List<UUID>> flagIds = dto.userFlags().isEmpty()
                            ? Mono.just(List.of())
                            : getFlagsByIds(dto.userFlags()).map(ReadFlagDto::id).collectList()
                            .doOnNext(ids -> rolesModelLinkService.addManyToManyLink(ids, savedUser.getId(),
                                    Flag.class,
                                    User.class));

                    Mono<List<UUID>> situationDataIds = dto.situationData().isEmpty()
                            ? Mono.just(List.of())
                            : getSituationDataByIds(dto.situationData()).map(ReadSituationDataDto::id).collectList()
                            .doOnNext(ids -> rolesModelLinkService.addManyToManyLink(ids, savedUser.getId(), SituationData.class, User.class));

                    Mono<List<UUID>> libraryDataIds = dto.libraryData().isEmpty()
                            ? Mono.just(List.of())
                            : getLibraryDataById(dto.libraryData()).map(ReadLibraryDataDto::id).collectList()
                            .doOnNext(ids -> rolesModelLinkService.addManyToManyLink(ids, savedUser.getId(), LibraryData.class, User.class));

                    Mono<List<UUID>> namespaceIds = dto.namespaces().isEmpty()
                            ? Mono.just(List.of())
                            : getNamespacesByIds(dto.namespaces()).map(ReadNamespaceDto::id).collectList()
                            .doOnNext(ids -> rolesModelLinkService.addManyToManyLink(ids, savedUser.getId(), Namespace.class, User.class));

                    Mono<List<UUID>> privilegeIds = dto.privileges().isEmpty()
                            ? Mono.just(List.of())
                            : getPrivilegesByIds(dto.privileges()).map(ReadPrivilegesDto::id).collectList()
                            .doOnNext(ids -> rolesModelLinkService.addManyToManyLink(ids, savedUser.getId(), Privilege.class, User.class));

                    Mono<List<UUID>> nodeIds = dto.nodes().isEmpty()
                            ? Mono.just(List.of())
                            : getNodesDtoById(dto.nodes()).map(ReadNodesDto::id).collectList()
                            .doOnNext(ids -> rolesModelLinkService.addManyToManyLink(ids, savedUser.getId(), Node.class, User.class));

                    return Mono.zip(flagIds, situationDataIds, libraryDataIds, namespaceIds, privilegeIds)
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
                                    tuple.getT1(), // flagIds
                                    tuple.getT2(), // situationDataIds
                                    tuple.getT3(), // libraryDataIds
                                    tuple.getT4(), // namespaceIds
                                    tuple.getT5() // privilegeIds
                            ));
                })
                .onErrorMap(e -> new DBException("Ошибка при сохранении пользователя"));
    }

    /**
     * Создает несколько Users.
     *
     * @param dtoList Список DTO для создания пользователей.
     * @return Flux с DTO созданных пользователей.
     */
    public Flux<ReadUserDto> createUsers(List<CreateUserDto> dtoList) {
        return Flux.fromIterable(dtoList)
                .flatMap(this::createUser)
                .onErrorMap(e -> new DBException("Ошибка при сохранении пользователей"));
    }

    /**
     * Получить пользователя по ID.
     *
     * @param id UUID пользователя.
     * @return Mono с DTO пользователя.
     */
    public Mono<ReadUserDto> getUserById(UUID id) {
        return userRepository.readUserById(id)
                .switchIfEmpty(Mono.error(new DBException("Пользователь не найден по ID: " + id)));
    }

    /**
     * Получить пользователя по Username.
     *
     * @param username Имя пользователя.
     * @return Mono с DTO пользователя.
     */
    public Mono<ReadUserDto> getUserByUsername(String username) {
        return userRepository.readUserByUsername(username)
                .switchIfEmpty(Mono.error(new DBException("Пользователь не найден по имени: " + username)));
    }

    /**
     * Аутентификация пользователя.
     *
     * @param authDto DTO с данными для аутентификации.
     * @return Mono<Void> с результатом аутентификации (успех или ошибка).
     */
    public Mono<Void> authenticateUser(AuthenticateUserDto authDto) {
        return getUserByUsername(authDto.username())
                .flatMap(user -> {
                    boolean passwordMatches = passwordEncoder.matches(authDto.password(), user.password());
                    if (!passwordMatches) {
                        return Mono.error(new SecurityException("Неверное имя пользователя или пароль"));
                    }
                    String jwt = jwtMarshallerService.serialize(new JwtDto(
                            user.id(),
                            user.username(),
                            userRepository.readPrivilegesByUserId(user.id())
                                    .map(privilege -> privilege.getId())
                                    .collectList().block(),
                            authDto.namespaceName(),
                            ZonedDateTime.now(),
                            ZonedDateTime.now().plus(expiresAfter, ChronoUnit.HOURS)
                    ));
                    return Mono.empty();
                });
    }

    //endregion

    //region ========================= Flag Methods =========================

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
    public Flux<ReadFlagDto> getFlagsByIds(List<UUID> ids) {
        return flagRepository.readFlagsById(ids).switchIfEmpty(Mono.error(new DBException("Данные не найдены по ID: " + ids)));
    }

    //endregion

    //region ========================= SituationData Methods =========================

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
    public Flux<ReadSituationDataDto> getSituationDataByIds(List<UUID> ids) {
        return situationDataRepository.readAllSituationDataById(ids);
    }

    //endregion

    //region ========================= LibraryData Methods =========================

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

    //region ========================= Node Methods =========================

    /**
     * Получить библиотечные данные по ID.
     *
     * @param id UUID библиотечных данных.
     * @return Mono с DTO библиотечных данных.
     */
    public Mono<ReadNodesDto> getNodesDtoById(UUID id) {
        return nodeRepository.readNodeById(id)
                .switchIfEmpty(Mono.error(new DBException("Нода не найдена по ID: " + id)));
    }

    /**
     * Получить библиотечные данные по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO библиотечных данных.
     */
    public Flux<ReadNodesDto> getNodesDtoById(List<UUID> ids) {
        return nodeRepository.readNodeById(ids);
    }

    //endregion

    //region ========================= Privileges Methods =========================

    /**
     * Получить привилегии по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO привилегий.
     */
    public Flux<ReadPrivilegesDto> getPrivilegesByIds(List<UUID> ids) {
        return privilegeRepository.readPrivilegesById(ids);
    }

    //endregion
}
