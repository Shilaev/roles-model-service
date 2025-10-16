package com.smk.rolesmodelservice.api;

import com.smk.rolesmodelservice.configuration.flux_gateway.DynamicRoutingService;
import com.smk.rolesmodelservice.data.DBEntityType;
import com.smk.rolesmodelservice.data.roles_model.LibraryData;
import com.smk.rolesmodelservice.data.roles_model.Privilege;
import com.smk.rolesmodelservice.data.roles_model.SituationData;
import com.smk.rolesmodelservice.dto.FirstInitializationDto;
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
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.CreateFlagToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.LibraryDataToEntity.CreateLibraryDataToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.LibraryDataToEntity.ReadLibraryDataToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.CreateNodeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.PutIntoNodeDto;
import com.smk.rolesmodelservice.dto.roles_model_link.NodeToEntity.ReadNodeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.PrivilegeToEntity.CreatePrivilegeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.PrivilegeToEntity.ReadPrivilegeToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.SituationDataToEntity.CreateSituationDataToEntityDto;
import com.smk.rolesmodelservice.dto.roles_model_link.SituationDataToEntity.ReadSituationDataToEntityDto;
import com.smk.rolesmodelservice.exception_handling.exception.DBException;
import com.smk.rolesmodelservice.interfaces.authentication.AuthStrategyType;
import com.smk.rolesmodelservice.service.RolesModelLinkService;
import com.smk.rolesmodelservice.service.RolesModelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController
@RequestMapping("roles-model")
@RequiredArgsConstructor
public class RolesModelController {

    private final RolesModelService service;
    private final RolesModelLinkService linkService;
    private final AtomicBoolean alreadyCalled = new AtomicBoolean(false);
    private final DynamicRoutingService dynamicRoutingService;
    private final WebClient webClient = WebClient.builder().build();
    private final Environment env;

    @RequestMapping("/dynamic-route/{*path}")
    public Mono<ResponseEntity<byte[]>> proxyAll(@PathVariable String path, ServerHttpRequest request) {
        HttpMethod method = request.getMethod();
        if (method == null) {
            return Mono.just(ResponseEntity.badRequest()
                    .body("Неизвестный HTTP метод".getBytes(StandardCharsets.UTF_8)));
        }

        Flux<DataBuffer> body = request.getBody();

        return dynamicRoutingService.determineRequestUri(request, path)
                .flatMap(uri -> webClient.method(method)
                        .uri(uri)
                        .headers(headers -> {
                            headers.addAll(request.getHeaders());
                            headers.remove("Host");
                        })
                        .body(BodyInserters.fromDataBuffers(body))
                        .exchangeToMono(clientResponse -> clientResponse.toEntity(byte[].class))
                )
                .onErrorResume(e -> Mono.just(ResponseEntity.status(500)
                        .body(e.getMessage().getBytes(StandardCharsets.UTF_8))));
    }

    //region ========================= Namespace Methods =========================

    @PostMapping("/create/namespace")
    private Mono<ResponseEntity<ReadNamespaceDto>> createNamespace(@Valid @RequestBody CreateNamespaceDto dto) {
        return service.createNamespace(dto).map(ResponseEntity::ok);
    }

    @PatchMapping("/update/namespace")
    private Mono<ResponseEntity<ReadNamespaceDto>> updateNamespace(@Valid @RequestBody UpdateNamespaceDto dto) {
        return service.updateNamespace(dto).map(ResponseEntity::ok);
    }

    @GetMapping("/read/namespace-by-id")
    public Mono<ResponseEntity<ReadNamespaceDto>> readNamespaceById(@RequestParam UUID id) {
        return service.getNamespaceById(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping("/read/namespace-by-ids")
    public Flux<ResponseEntity<ReadNamespaceDto>> readNamespaceByIds(@RequestParam List<UUID> ids) {
        return service.getNamespacesById(ids)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/read/namespace-by-title")
    public Mono<ResponseEntity<ReadNamespaceDto>> readNamespaceByTitle(@RequestParam String title) {
        return service.getNamespaceByTitle(title)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    //todo: @DeleteMapping...namespaceId...

    //endregion

    //region ========================= Node Methods =========================

    @PostMapping("/create/node")
    private Mono<ResponseEntity<ReadNodeDto>> createNode(@Valid @RequestBody CreateNodeDto dto) {
        return service.createNode(dto).map(ResponseEntity::ok);
    }

    @GetMapping("/read/node-by-id")
    private Mono<ResponseEntity<ReadNodeDto>> readNodeById(@RequestParam UUID id) {
        return service.getNodeById(id).map(ResponseEntity::ok);
    }

    @GetMapping("/read/node-by-ids")
    private Flux<ResponseEntity<ReadNodeDto>> readNodeByIds(@RequestParam List<UUID> ids) {
        return service.getNodeById(ids).map(ResponseEntity::ok);
    }

    @GetMapping("/read/node-by-path")
    private Mono<ResponseEntity<ReadNodeDto>> readNodeByPath(@RequestParam String path) {
        return service.getNodeByPath(path).map(ResponseEntity::ok);
    }

    @GetMapping("/pull-all-from/node")
    private Mono<ResponseEntity<PullAllFromNodeDto>> pullAllFromNode(@RequestParam UUID id) {
        return linkService.getAllEntitiesIdsFromNode(id).map(ResponseEntity::ok);
    }

    @PatchMapping("/update/node")
    private Mono<ResponseEntity<ReadNodeDto>> updateNode(@Valid @RequestBody UpdateNodeDto dto) {
        return service.updateNode(dto).map(ResponseEntity::ok);
    }

    @PostMapping("/put-into/node")
    private Mono<ResponseEntity<ReadNodeToEntityDto>> putIntoNode(@Valid @RequestBody PutIntoNodeDto dto) {
        // Проверяем entityType перед операциями
        Mono<ReadNodeToEntityDto> result;
        if (dto.dBEntityType().equals(DBEntityType.Node)) {
            // Если entityType == "Node", выполняем putNodeIntoNode
            result = service.putNodeIntoNode(dto.nodeId(), dto.entityId());
        } else {
            // Иначе, выполняем createNodeToEntity
            result = linkService.createNodeToEntity(new CreateNodeToEntityDto(dto.nodeId(), dto.entityId(), dto.dBEntityType()));
        }
        return result.map(ResponseEntity::ok);
    }


    //endregion

    //region ========================= User Methods =========================

    @PostMapping("/create/user")
    private Mono<ResponseEntity<ReadUserDto>> createUser(@Valid @RequestBody CreateUserDto dto) {
        return service.createUser(dto).map(ResponseEntity::ok);
    }

    @GetMapping("/read/user-by-id")
    private Mono<ResponseEntity<ReadUserDto>> readUserById(@RequestParam UUID id) {
        return service.getUserById(id).map(ResponseEntity::ok);
    }

    @GetMapping("/read/user-only-by-id")
    private Mono<ResponseEntity<ReadUserDto>> readUserOnlyById(@RequestParam UUID id) {
        return service.getUserById(id).map(ResponseEntity::ok);
    }

    @GetMapping("/read/user-only-by-username")
    private Mono<ResponseEntity<ReadUserOnlyDto>> readUserOnlyByUsername(@RequestParam String username) {
        return service.getUserOnlyByUsername(username).map(ResponseEntity::ok);
    }

    @GetMapping("/read/user-with-flag-by-id")
    private Mono<ResponseEntity<ReadUserWithFlagDto>> readUserWithFlagById(@RequestParam UUID id) {
        return service.getUserWithFlagById(id).map(ResponseEntity::ok);
    }

    @PatchMapping("/update/user")
    private Mono<ResponseEntity<ReadUserOnlyDto>> updateUser(@Valid @RequestBody UpdateOnlyUserDto dto) {
        return service.updateUser(dto).map(ResponseEntity::ok);
    }

    //endregion

    //region ========================= Privilege Methods =========================

    @PostMapping("/create/privilege")
    private Mono<ResponseEntity<ReadPrivilegeDto>> createPrivilege(@Valid @RequestBody CreatePrivilegeDto dto) {
        return service.createPrivilege(dto).map(ResponseEntity::ok);
    }

    @PostMapping("/create/privilege-link")
    private Mono<ResponseEntity<ReadPrivilegeToEntityDto>> createPrivilegeLink(@Valid @RequestBody CreatePrivilegeToEntityDto dto) {
        return linkService.addManyToManyLink(dto.privilegeId(), Privilege.class, List.of(dto.entityId()),
                dto.DBEntityType()).then(
                linkService.readPrivilegeToEntityById(dto.privilegeId(), dto.entityId()).map(ResponseEntity::ok)
        );
    }

    @GetMapping("/read/privilege-by-id")
    private Mono<ResponseEntity<ReadPrivilegeDto>> readPrivilegeById(@RequestParam UUID id) {
        return service.getPrivilegesById(id).map(ResponseEntity::ok);
    }

    @GetMapping("/read/privilege-by-ids")
    private Flux<ResponseEntity<ReadPrivilegeDto>> readPrivilegeByIds(@RequestParam List<UUID> ids) {
        return service.getPrivilegesById(ids).map(ResponseEntity::ok);
    }

    @PatchMapping("/update/privilege")
    private Mono<ResponseEntity<ReadPrivilegeDto>> updatePrivilege(@Valid @RequestBody UpdatePrivilegeDto dto) {
        return service.updatePrivilege(dto).map(ResponseEntity::ok);
    }

    //endregion

    //region ========================= Flag Methods =========================

    @PostMapping("/create/flag")
    private Mono<ResponseEntity<ReadFlagDto>> createFlag(@Valid @RequestBody CreateFlagDto dto) {
        return service.createFlag(dto).map(ResponseEntity::ok);
    }

    @PostMapping("/create/flag-link")
    private Mono<ResponseEntity<ReadFlagToEntityDto>> createFlagLink(@Valid @RequestBody CreateFlagToEntityDto dto) {
        return linkService.addFlagToEntityLink(dto.flagId(), dto.entityId(), dto.booleanValue(), dto.DBEntityType()).map(ResponseEntity::ok);
    }

    @GetMapping("/read/flag-by-id")
    private Mono<ResponseEntity<ReadFlagDto>> readFlagById(@RequestParam UUID id) {
        return service.getFlagById(id).map(ResponseEntity::ok);
    }

    @GetMapping("/read/flag-by-ids")
    private Flux<ResponseEntity<ReadFlagDto>> readFlag(@RequestParam List<UUID> id) {
        return service.getFlagById(id).map(ResponseEntity::ok);
    }

    @PatchMapping("/update/flag")
    private Mono<ResponseEntity<ReadFlagDto>> updateFlag(@Valid @RequestBody UpdateFlagDto dto) {
        return service.updateFlag(dto).map(ResponseEntity::ok);
    }
    //endregion

    //region ========================= Situation Data Methods =========================

    @PostMapping("/create/situation-data")
    private Mono<ResponseEntity<ReadSituationDataDto>> createSituationData(@Valid @RequestBody CreateSituationDataDto dto) {
        return service.createSituationData(dto).map(ResponseEntity::ok);
    }

    @PostMapping("create/situation-data-link")
    private Mono<ResponseEntity<ReadSituationDataToEntityDto>> createSituationDataLink(@Valid @RequestBody CreateSituationDataToEntityDto dto) {
        return linkService.addManyToManyLink(dto.situationDataId(), SituationData.class, List.of(dto.entityId()), dto.DBEntityType())
                .then(linkService.readSituationDataToEntityById(dto.situationDataId(), dto.entityId())
                        .map(ResponseEntity::ok)
                );
    }


    @GetMapping("/read/situation-data-by-id")
    private Mono<ResponseEntity<ReadSituationDataDto>> readSituationDataById(@RequestParam UUID id) {
        return service.getSituationDataById(id).map(ResponseEntity::ok);
    }

    @GetMapping("/read/situation-data-by-ids")
    private Flux<ResponseEntity<ReadSituationDataDto>> readSituationData(@RequestParam List<UUID> ids) {
        return service.getSituationDataById(ids).map(ResponseEntity::ok);
    }

    @PatchMapping("/update/situation-data")
    private Mono<ResponseEntity<ReadSituationDataDto>> updateSituationData(@Valid @RequestBody UpdateSituationDataDto dto) {
        return service.updateSituationData(dto).map(ResponseEntity::ok);
    }

    //endregion

    //region ========================= Library Data Methods =========================

    @PostMapping("/create/library-data")
    private Mono<ResponseEntity<ReadLibraryDataDto>> createLibraryData(@Valid @RequestBody CreateLibraryDataDto dto) {
        return service.createLibraryData(dto).map(ResponseEntity::ok);
    }

    @PostMapping("/create/library-data-link")
    private Mono<ResponseEntity<ReadLibraryDataToEntityDto>> createLibraryDataLink(@Valid @RequestBody CreateLibraryDataToEntityDto dto) {
        return linkService.addManyToManyLink(dto.libraryDataId(), LibraryData.class, List.of(dto.entityId()), dto.DBEntityType()).then(
                linkService.readLibraryDataToEntityById(dto.libraryDataId(), dto.entityId()).map(ResponseEntity::ok)
        );
    }

    @GetMapping("/read/library-data-by-id")
    private Mono<ResponseEntity<ReadLibraryDataDto>> readLibraryData(@RequestParam UUID id) {
        return service.getLibraryDataById(id).map(ResponseEntity::ok);
    }

    @GetMapping("/read/library-data-by-ids")
    private Flux<ResponseEntity<ReadLibraryDataDto>> readLibraryData(@RequestParam List<UUID> ids) {
        return service.getLibraryDataById(ids).map(ResponseEntity::ok);
    }

    @PatchMapping("/update/library-data")
    private Mono<ResponseEntity<ReadLibraryDataDto>> updateLibraryData(@Valid @RequestBody UpdateLibraryDataDto dto) {
        return service.updateLibraryData(dto).map(ResponseEntity::ok);
    }

    //endregion

    //region ========================= Authentication Methods =========================

    @PostMapping("/auth/authenticate")
    private Mono<ResponseEntity<String>> authenticateUser(@Valid @RequestBody AuthenticationDto dto) {
        return service.authenticateUser(dto).map(ResponseEntity::ok); // отдаст JWT
    }

    @PostMapping("/auth/first-initialization")
    public Mono<ResponseEntity<String>> firstInitialization(@RequestBody FirstInitializationDto dto) {
        // Проверяем, был ли уже вызов и блокируем повторные вызовы
        boolean isTestProfile = Arrays.asList(env.getActiveProfiles()).contains("develop"); // Игнорировать, если профиль тестовый
        if (!isTestProfile) {
            if (alreadyCalled.get())
                return Mono.just(ResponseEntity.status(HttpStatus.FORBIDDEN).body("Already initialized"));
            if (!alreadyCalled.compareAndSet(false, true))
                return Mono.just(ResponseEntity.status(HttpStatus.FORBIDDEN).body("Already initialized"));
        }

        // Создаём root-namespaceId
        Mono<ReadNamespaceDto> namespaceMono = service.createNamespace(new CreateNamespaceDto(
                "root-namespaceId",
                "Пространство имен, инициализированное для root namespaceId"
        ));

        return namespaceMono.flatMap(namespace -> {

            Mono<ReadPrivilegeDto> privilegeMono = service.createPrivilege(new CreatePrivilegeDto("ROOT_ADMIN",
                    namespace.id()));

            return privilegeMono.flatMap(privilege ->
                    service.createUser(new CreateUserDto(
                                    dto.username(),
                                    dto.password(),
                                    true,
                                    null,
                                    null,
                                    false,
                                    null,
                                    null,
                                    false,
                                    List.of(new LinkedEntities(
                                                    namespace.id(),
                                                    null,
                                                    null,
                                                    null,
                                                    List.of(privilege.id()),
                                                    null
                                            )
                                    )
                            )).flatMap(readUserDto -> {
                                // Аутентификация пользователя и возврат токена
                                return authenticateUser(new AuthenticationDto(
                                        dto.username(),
                                        dto.password(),
                                        List.of(namespace.title()),
                                        AuthStrategyType.USERNAME_PASSWORD
                                ));
                            })
                            .onErrorMap(throwable -> new DBException("Ошибка инициализации", throwable.getCause()))
            );
        });

    }

    //endregion

}
