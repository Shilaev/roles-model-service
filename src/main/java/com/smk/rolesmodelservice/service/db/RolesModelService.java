package com.smk.rolesmodelservice.service.db;

import com.smk.rolesmodelservice.data.roles_model.Namespace;
import com.smk.rolesmodelservice.data.roles_model.User;
import com.smk.rolesmodelservice.dto.aditional_data.ReadFlagDto;
import com.smk.rolesmodelservice.dto.aditional_data.ReadLibraryDataDto;
import com.smk.rolesmodelservice.dto.aditional_data.ReadPrivilegesDto;
import com.smk.rolesmodelservice.dto.aditional_data.ReadSituationDataDto;
import com.smk.rolesmodelservice.dto.namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.namespace.UpdateNamespaceDto;
import com.smk.rolesmodelservice.dto.user.AuthenticateUserDto;
import com.smk.rolesmodelservice.dto.user.CreateUserDto;
import com.smk.rolesmodelservice.dto.user.ReadUserDto;
import com.smk.rolesmodelservice.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RolesModelService {

    private final FlagRepository flagRepository;
    private final SituationDataRepository situationDataRepository;
    private final LibraryDataRepository libraryDataRepository;
    private final UserRepository userRepository;
    private final NamespaceRepository namespaceRepository;
    private final AdditionalDataService additionalDataService;
    private final PasswordEncoder passwordEncoder;
    private final PrivilegeRepository privilegeRepository;

    //region ========================= Namespace Methods =========================

    /**
     * Создает новую Namespace.
     *
     * @param dto DTO с данными для создания Namespace.
     * @return Mono с созданной Namespace.
     */
    public Mono<Namespace> createNamespace(CreateNamespaceDto dto) {
        Namespace namespace = new Namespace(dto.title(), dto.description());
        return namespaceRepository.save(namespace)
                .onErrorMap(e -> new RuntimeException("Ошибка при сохранении Namespace", e));
    }

    /**
     * Создает несколько новых Namespaces.
     *
     * @param dtoList Список DTO для создания Namespaces.
     * @return Flux с созданными Namespaces.
     */
    public Flux<Namespace> createNamespaces(List<CreateNamespaceDto> dtoList) {
        return Flux.fromIterable(dtoList)
                .flatMap(this::createNamespace)
                .onErrorMap(e -> new RuntimeException("Ошибка при сохранении Namespaces", e));
    }

    /**
     * Получить Namespace по ID.
     *
     * @param id UUID Namespace.
     * @return Mono с DTO Namespace.
     */
    public Mono<ReadNamespaceDto> getNamespaceById(UUID id) {
        return namespaceRepository.readNamespaceById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Namespace не найден по ID: " + id)));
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
     * Получить Namespace по названию.
     *
     * @param title Название Namespace.
     * @return Mono с DTO Namespace.
     */
    public Mono<ReadNamespaceDto> getNamespaceByTitle(String title) {
        return namespaceRepository.readNamespaceByTitle(title)
                .switchIfEmpty(Mono.error(new RuntimeException("Namespace не найден по названию: " + title)));
    }

    /**
     * Обновить существующий Namespace.
     *
     * @param updates DTO с обновлениями.
     * @return Mono с обновленным DTO Namespace.
     */
    public Mono<ReadNamespaceDto> updateNamespace(UpdateNamespaceDto updates) {
        return namespaceRepository.readNamespaceById(updates.id())
                .switchIfEmpty(Mono.error(new RuntimeException("Namespace не найден по ID: " + updates.id())))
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
     * Создает нового пользователя.
     *
     * @param dto DTO с данными для создания пользователя.
     * @return Mono с DTO созданного пользователя.
     */
    public Mono<ReadUserDto> createUser(CreateUserDto dto) {
        User user = new User(
                dto.username(),
                passwordEncoder.encode(dto.password()),
                dto.isEnabled(),
                dto.disabledReason(),
                dto.disabledAt(),
                dto.isBlocked(),
                dto.blockedReason(),
                dto.blockedAt()
        );

        return userRepository.save(user)
                .flatMap(savedUser -> {
                    // Получаем все связанные данные по пользователю асинхронно
                    Mono<List<UUID>> flagsMono = dto.userFlags().isEmpty()
                            ? Mono.just(List.of())
                            : readFlags(dto.userFlags()).map(ReadFlagDto::id).collectList();

                    Mono<List<UUID>> situationDataMono = dto.situationData().isEmpty()
                            ? Mono.just(List.of())
                            : readSituationData(dto.situationData()).map(ReadSituationDataDto::id).collectList();

                    Mono<List<UUID>> libraryDataMono = dto.libraryData().isEmpty()
                            ? Mono.just(List.of())
                            : readLibraryData(dto.libraryData()).map(ReadLibraryDataDto::id).collectList();

                    Mono<List<UUID>> namespacesMono = dto.namespaces().isEmpty()
                            ? Mono.just(List.of())
                            : getNamespacesByIds(dto.namespaces()).map(ReadNamespaceDto::id).collectList();

                    Mono<List<UUID>> privilegesMono = dto.privileges().isEmpty()
                            ? Mono.just(List.of())
                            : readPrivileges(dto.privileges()).map(ReadPrivilegesDto::id).collectList();

                    return Mono.zip(flagsMono, situationDataMono, libraryDataMono, namespacesMono, privilegesMono)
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
                                    tuple.getT1(),
                                    tuple.getT2(),
                                    tuple.getT3(),
                                    tuple.getT4(),
                                    tuple.getT5()
                            ));
                })
                .onErrorMap(e -> new RuntimeException("Ошибка при сохранении пользователя", e));
    }

    /**
     * Создает несколько пользователей.
     *
     * @param dtoList Список DTO для создания пользователей.
     * @return Flux с DTO созданных пользователей.
     */
    public Flux<ReadUserDto> createUsers(List<CreateUserDto> dtoList) {
        return Flux.fromIterable(dtoList)
                .flatMap(this::createUser)
                .onErrorMap(e -> new RuntimeException("Ошибка при сохранении пользователей", e));
    }

    /**
     * Получить пользователя по ID.
     *
     * @param id UUID пользователя.
     * @return Mono с DTO пользователя.
     */
    public Mono<ReadUserDto> getUserById(UUID id) {
        return userRepository.readUserById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Пользователь не найден по ID: " + id)));
    }

    /**
     * Получить пользователя по имени пользователя.
     *
     * @param username Имя пользователя.
     * @return Mono с DTO пользователя.
     */
    public Mono<ReadUserDto> getUserByUsername(String username) {
        return userRepository.readUserByUsername(username)
                .switchIfEmpty(Mono.error(new RuntimeException("Пользователь не найден по имени: " + username)));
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
                        return Mono.error(new RuntimeException("Неверное имя пользователя или пароль"));
                    }
                    // TODO: Добавить логику генерации JWT или другую после успешной аутентификации
                    return Mono.empty();
                });
    }

    //endregion

    //region ========================= Read Methods =========================

    /**
     * Получить флаг по ID.
     *
     * @param id UUID флага.
     * @return Mono с DTO флага.
     */
    public Mono<ReadFlagDto> getFlagById(UUID id) {
        return flagRepository.readFlagById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Флаг не найден по ID: " + id)));
    }

    /**
     * Получить флаги по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO флагов.
     */
    public Flux<ReadFlagDto> readFlags(List<UUID> ids) {
        return flagRepository.readFlagsById(ids).switchIfEmpty(Mono.error(new RuntimeException("Данные не найдены по ID: " + ids)));
    }

    /**
     * Получить данные ситуации по ID.
     *
     * @param id UUID данных ситуации.
     * @return Mono с DTO данных ситуации.
     */
    public Mono<ReadSituationDataDto> getSituationDataById(UUID id) {
        return situationDataRepository.readSituationDataById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Данные не найдены по ID: " + id)));
    }

    /**
     * Получить данные ситуации по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO данных ситуации.
     */
    public Flux<ReadSituationDataDto> readSituationData(List<UUID> ids) {
        return situationDataRepository.readAllSituationDataById(ids);
    }

    /**
     * Получить библиотечные данные по ID.
     *
     * @param id UUID библиотечных данных.
     * @return Mono с DTO библиотечных данных.
     */
    public Mono<ReadLibraryDataDto> getLibraryDataById(UUID id) {
        return libraryDataRepository.readLibraryDataById(id)
                .switchIfEmpty(Mono.error(new RuntimeException("Библиотечные данные не найдены по ID: " + id)));
    }

    /**
     * Получить библиотечные данные по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO библиотечных данных.
     */
    public Flux<ReadLibraryDataDto> readLibraryData(List<UUID> ids) {
        return libraryDataRepository.readLibraryDataById(ids);
    }

    /**
     * Получить привилегии по списку ID.
     *
     * @param ids Список UUID.
     * @return Flux с DTO привилегий.
     */
    public Flux<ReadPrivilegesDto> readPrivileges(List<UUID> ids) {
        return privilegeRepository.readPrivilegesById(ids);
    }

    //endregion
}
