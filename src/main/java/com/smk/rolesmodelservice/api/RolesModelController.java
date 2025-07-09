//package com.smk.rolesmodelservice.api;
//
//import com.smk.rolesmodelservice.dto.roles_model.Flag.CreateFlagDto;
//import com.smk.rolesmodelservice.dto.roles_model.Flag.ReadFlagDto;
//import com.smk.rolesmodelservice.dto.roles_model.LibraryData.CreateLibraryDataDto;
//import com.smk.rolesmodelservice.dto.roles_model.LibraryData.ReadLibraryDataDto;
//import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
//import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
//import com.smk.rolesmodelservice.dto.roles_model.Namespace.UpdateNamespaceDto;
//import com.smk.rolesmodelservice.dto.roles_model.Node.CreateNodeDto;
//import com.smk.rolesmodelservice.dto.roles_model.Node.ReadNodeDto;
//import com.smk.rolesmodelservice.dto.roles_model.Node.UpdateNodeDto;
//import com.smk.rolesmodelservice.dto.roles_model.Privilege.CreatePrivilegeDto;
//import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegeDto;
//import com.smk.rolesmodelservice.dto.roles_model.SituationData.CreateSituationDataDto;
//import com.smk.rolesmodelservice.dto.roles_model.SituationData.ReadSituationDataDto;
//import com.smk.rolesmodelservice.dto.roles_model.User.*;
//import com.smk.rolesmodelservice.exception_handling.exception.DBException;
//import com.smk.rolesmodelservice.service.RolesModelLinkService;
//import com.smk.rolesmodelservice.service.RolesModelService;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//import reactor.core.publisher.Flux;
//import reactor.core.publisher.Mono;
//
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//import java.util.concurrent.atomic.AtomicBoolean;
//
//@RestController
//@RequestMapping("roles-model")
//@RequiredArgsConstructor
//public class RolesModelController {
//
//    private final RolesModelService service;
//    private final RolesModelLinkService linkService;
//    private final AtomicBoolean alreadyCalled = new AtomicBoolean(false);
//
//    //region ========================= Namespace Methods =========================
//
//    @PostMapping("create/namespace")
//    private Mono<ResponseEntity<ReadNamespaceDto>> createNamespace(@Valid @RequestBody CreateNamespaceDto dto) {
//        return service.createNamespace(dto).map(ResponseEntity::ok);
//    }
//
//    @PatchMapping("update/namespace")
//    private Mono<ResponseEntity<ReadNamespaceDto>> updateNamespace(@Valid @RequestBody UpdateNamespaceDto dto) {
//        return service.updateNamespace(dto).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/namespace")
//    private Mono<ResponseEntity<ReadNamespaceDto>> readNamespace(@Valid @RequestBody UUID id) {
//        return service.getNamespaceById(id).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/namespace")
//    private Flux<ResponseEntity<ReadNamespaceDto>> readNamespace(@Valid @RequestBody List<UUID> ids) {
//        return service.getNamespacesById(ids).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/namespace")
//    private Mono<ResponseEntity<ReadNamespaceDto>> readNamespace(@Valid @RequestBody String title) {
//        return service.getNamespaceByTitle(title).map(ResponseEntity::ok);
//    }
//
//    //todo: @DeleteMapping...namespace...
//
//    //endregion
//
//    //region ========================= Node Methods =========================
//
//    @PostMapping("create/node")
//    private Mono<ResponseEntity<ReadNodeDto>> createNode(@Valid @RequestBody CreateNodeDto dto) {
//        return service.createNode(dto).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/node")
//    private Mono<ResponseEntity<ReadNodeDto>> readNode(@Valid @RequestBody UUID id) {
//        return service.getNodeById(id).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/node")
//    private Flux<ResponseEntity<ReadNodeDto>> readNode(@Valid @RequestBody List<UUID> ids) {
//        return service.getNodeById(ids).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/node")
//    private Mono<ResponseEntity<ReadNodeDto>> readNode(@Valid @RequestBody String path) {
//        return service.getNodeByPath(path).map(ResponseEntity::ok);
//    }
//
//    @PatchMapping("update/node")
//    private Mono<ResponseEntity<ReadNodeDto>> updateNode(@Valid @RequestBody UpdateNodeDto dto) {
//        return service.updateNode(dto).map(ResponseEntity::ok);
//    }
//
//    //endregion
//
//    //region ========================= User Methods =========================
//
//    @PostMapping("create/user")
//    private Mono<ResponseEntity<ReadUserDto>> createNamespace(@Valid @RequestBody CreateUserDto dto) {
//        return service.createUser(dto).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/user")
//    private Mono<ResponseEntity<ReadUserDto>> readUser(@Valid @RequestBody UUID id) {
//        return service.getUserById(id).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/user-only")
//    private Mono<ResponseEntity<ReadUserDto>> readUserOnly(@Valid @RequestBody UUID id) {
//        return service.getUserById(id).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/user-only")
//    private Mono<ResponseEntity<ReadUserOnlyDto>> readUserOnly(@Valid @RequestBody String username) {
//        return service.getUserOnlyByUsername(username).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/user-with-flag")
//    private Mono<ResponseEntity<ReadUserWithFlagDto>> readUserWithFlag(@Valid @RequestBody UUID id) {
//        return service.getUserByIdWithFlag(id).map(ResponseEntity::ok);
//    }
//
//    /*    @PatchMapping("update/user")
//    private Mono<ResponseEntity<ReadUserDto>> updateUser(@Valid @RequestBody UpdateUserDto dto) {
//        return service.updateUser(dto).map(ResponseEntity::ok);
//    }*/
//
//    //endregion
//
//    //region ========================= Privileges Methods =========================
//
//    @PostMapping("create/privilege")
//    private Mono<ResponseEntity<ReadPrivilegeDto>> createPrivilege(@Valid @RequestBody CreatePrivilegeDto dto) {
//        return service.createPrivilege(dto).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/privilege")
//    private Mono<ResponseEntity<ReadPrivilegeDto>> readPrivilege(@Valid @RequestBody UUID id) {
//        return service.getPrivilegesById(id).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/privilege")
//    private Flux<ResponseEntity<ReadPrivilegeDto>> readPrivilege(@Valid @RequestBody List<UUID> ids) {
//        return service.getPrivilegesById(ids).map(ResponseEntity::ok);
//    }
//
//    /*    @PatchMapping("update/privilege")
//    private Mono<ResponseEntity<ReadPrivilegeDto>> updatePrivilege(@Valid @RequestBody UpdatePrivilegeDto dto) {
//        return service.updatePrivilege(dto).map(ResponseEntity::ok);
//    }*/
//
//    //endregion
//
//    //region ========================= Flag Methods =========================
//
//    @PostMapping("create/flag")
//    private Mono<ResponseEntity<ReadFlagDto>> createFlag(@Valid @RequestBody CreateFlagDto dto) {
//        return service.createFlag(dto).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/flag")
//    private Mono<ResponseEntity<ReadFlagDto>> readFlag(@Valid @RequestBody UUID id) {
//        return service.getFlagById(id).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/flag")
//    private Flux<ResponseEntity<ReadFlagDto>> readFlag(@Valid @RequestBody List<UUID> id) {
//        return service.getFlagById(id).map(ResponseEntity::ok);
//    }
//
//    /*    @PatchMapping("update/flag")
//    private Mono<ResponseEntity<ReadFlagDto>> updateFlag(@Valid @RequestBody UpdateFlagDto dto) {
//        return service.updateFlag(dto).map(ResponseEntity::ok);
//    }*/
//    //endregion
//
//    //region ========================= SituationData Methods =========================
//
//    @PostMapping("create/situation-data")
//    private Mono<ResponseEntity<ReadSituationDataDto>> createSituationData(@Valid @RequestBody CreateSituationDataDto dto) {
//        return service.createSituationData(dto).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/situation-data")
//    private Mono<ResponseEntity<ReadSituationDataDto>> readSituationData(@Valid @RequestBody UUID id) {
//        return service.getSituationDataById(id).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/situation-data")
//    private Flux<ResponseEntity<ReadSituationDataDto>> readSituationData(@Valid @RequestBody List<UUID> ids) {
//        return service.getSituationDataById(ids).map(ResponseEntity::ok);
//    }
//
//    /*    @PatchMapping("update/situation-data")
//    private Mono<ResponseEntity<ReadSituationDataDto>> updateSituationData(@Valid @RequestBody UpdateSituationDataDto dto) {
//        return service.updateSituationData(dto).map(ResponseEntity::ok);*/
//
//    //endregion
//
//    //region ========================= LibraryData Methods =========================
//
//    @PostMapping("create/library-data")
//    private Mono<ResponseEntity<ReadLibraryDataDto>> createLibraryData(@Valid @RequestBody CreateLibraryDataDto dto) {
//        return service.createLibraryData(dto).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/library-data")
//    private Mono<ResponseEntity<ReadLibraryDataDto>> readLibraryData(@Valid @RequestBody UUID id) {
//        return service.getLibraryDataById(id).map(ResponseEntity::ok);
//    }
//
//    @GetMapping("read/library-data")
//    private Flux<ResponseEntity<ReadLibraryDataDto>> readLibraryData(@Valid @RequestBody List<UUID> ids) {
//        return service.getLibraryDataById(ids).map(ResponseEntity::ok);
//    }
//
//    /*    @PatchMapping("update/library-data")
//    private Mono<ResponseEntity<ReadLibraryDataDto>> updateLibraryData(@Valid @RequestBody UpdateLibraryDataDto dto) {
//        return service.updateLibraryData(dto).map(ResponseEntity::ok);
//        */
//
//    //endregion
//
//    //region ========================= Authentication Methods =========================
//
//    @PostMapping("auth/authenticate")
//    private Mono<ResponseEntity<String>> authenticateUser(@Valid @RequestBody AuthenticateUserDto dto) {
//        return service.authenticateUser(dto).map(ResponseEntity::ok); // отдаст JWT
//    }
//
//    @PostMapping("auth/first-initialization")
//    public Mono<ResponseEntity<String>> firstInitialization() {
//        // Проверяем, был ли уже вызов и блокируем повторные вызовы
//        if (alreadyCalled.get()) {
//            return Mono.just(ResponseEntity.status(HttpStatus.FORBIDDEN).body("Already initialized"));
//        }
//        if (!alreadyCalled.compareAndSet(false, true)) {
//            return Mono.just(ResponseEntity.status(HttpStatus.FORBIDDEN).body("Already initialized"));
//        }
//
//        // Создаём namespace
//        Mono<ReadNamespaceDto> namespaceMono = service.createNamespace(new CreateNamespaceDto(
//                "root-namespace",
//                "initialized root namespace"
//        ));
//
//        return namespaceMono.flatMap(namespace -> {
//                    // Создаём rootNode и сохраняем результат в переменную
//                    return service.createNode(new CreateNodeDto(
//                            "root",
//                            "Namespace",
//                            null,
//                            namespace.id()
//                    )).flatMap(rootNode -> {
//                        // Создаём subRootNode, используя rootNode.id()
//                        Mono<ReadNodeDto> subRootNodeMono = service.createNode(new CreateNodeDto(
//                                "sub-root",
//                                "Group",
//                                rootNode.id(),
//                                namespace.id()
//                        ));
//
//                        Mono<ReadFlagDto> isSiaUserFlagMono = service.createFlag(new CreateFlagDto("isSiaUser "));
//                        Mono<ReadPrivilegeDto> adminPrivilegeMono = service.createPrivilege(new CreatePrivilegeDto("admin"));
//
//                        // Ждём subRootNode, флаг и привилегию
//                        return Mono.zip(subRootNodeMono, isSiaUserFlagMono, adminPrivilegeMono)
//                                .flatMap(tuple -> {
//                                    ReadNodeDto subRootNode = tuple.getT1();
//                                    ReadFlagDto isSiaUserFlag = tuple.getT2();
//                                    ReadPrivilegeDto adminPrivilege = tuple.getT3();
//
//                                    // Создаём пользователя с нужными параметрами
//                                    return service.createUser(new CreateUserDto(
//                                            "root-admin",
//                                            "root-admin",
//                                            true,
//                                            null,
//                                            null,
//                                            false,
//                                            null,
//                                            null,
//                                            Map.of(isSiaUserFlag.id(), false),
//                                            null,
//                                            null,
//                                            List.of(namespace.id()),
//                                            List.of(adminPrivilege.id()),
//                                            List.of(rootNode.id(), subRootNode.id())
//                                    ));
//                                }).flatMap(readUserDto -> {
//                                    // Аутентификация пользователя и возврат токена
//                                    return authenticateUser(new AuthenticateUserDto(
//                                            readUserDto.username(),
//                                            "root-admin",
//                                            List.of(namespace.title())
//                                    ));
//                                });
//                    });
//                })
//                // Возвращаем успешный ответ с токеном
//                .map(token -> token)
//                .onErrorMap(throwable -> new DBException("Ошибка инициализации"));
//    }
//
//    //endregion
//
//}
