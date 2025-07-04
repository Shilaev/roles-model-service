package com.smk.rolesmodelservice.api;

import com.smk.rolesmodelservice.dto.roles_model.Flag.CreateFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.Flag.ReadFlagDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.CreateNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.ReadNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.CreatePrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.User.AuthenticateUserDto;
import com.smk.rolesmodelservice.dto.roles_model.User.CreateUserDto;
import com.smk.rolesmodelservice.dto.roles_model.User.ReadUserDto;
import com.smk.rolesmodelservice.exception_handling.exception.DBException;
import com.smk.rolesmodelservice.service.RolesModelLinkService;
import com.smk.rolesmodelservice.service.RolesModelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

@RestController
@RequestMapping("roles-model")
@RequiredArgsConstructor
public class RolesModelController {

    private final RolesModelService service;
    private final RolesModelLinkService linkService;
    private final AtomicBoolean alreadyCalled = new AtomicBoolean(false);

    @PostMapping("register/namespace")
    private Mono<ResponseEntity<ReadNamespaceDto>> registrateNamespace(@Valid @RequestBody CreateNamespaceDto dto) {
        return service.createNamespace(dto).map(ResponseEntity::ok);
    }

    @PostMapping("register/privilege")
    private Mono<ResponseEntity<ReadPrivilegeDto>> privilegeNamespace(@Valid @RequestBody CreatePrivilegeDto dto) {
        return service.createPrivilege(dto).map(ResponseEntity::ok);
    }

    @PostMapping("register/user")
    private Mono<ResponseEntity<ReadUserDto>> registrateNamespace(@Valid @RequestBody CreateUserDto dto) {
        return service.createUser(dto).map(ResponseEntity::ok);
    }

    @PostMapping("auth/authenticate")
    private Mono<ResponseEntity<String>> authenticateUser(@Valid @RequestBody AuthenticateUserDto dto) {
        return service.authenticateUser(dto).map(ResponseEntity::ok); // отдаст JWT
    }

    @PostMapping("auth/first-initialization")
    public Mono<ResponseEntity<String>> firstInitialization() {
        // Проверяем, был ли уже вызов и блокируем повторные вызовы
        if (alreadyCalled.get()) {
            return Mono.just(ResponseEntity.status(HttpStatus.FORBIDDEN).body("Already initialized"));
        }
        if (!alreadyCalled.compareAndSet(false, true)) {
            return Mono.just(ResponseEntity.status(HttpStatus.FORBIDDEN).body("Already initialized"));
        }

        // Создаём namespace
        Mono<ReadNamespaceDto> namespaceMono = service.createNamespace(new CreateNamespaceDto(
                "root-namespace",
                "initialized root namespace"
        ));

        return namespaceMono.flatMap(namespace -> {
                    // Создаём rootNode и сохраняем результат в переменную
                    return service.createNode(new CreateNodeDto(
                            "root",
                            "Namespace",
                            null,
                            namespace.id()
                    )).flatMap(rootNode -> {
                        // Создаём subRootNode, используя rootNode.id()
                        Mono<ReadNodeDto> subRootNodeMono = service.createNode(new CreateNodeDto(
                                "sub-root",
                                "Group",
                                rootNode.id(),
                                namespace.id()
                        ));

                        Mono<ReadFlagDto> isSiaUserFlagMono = service.createFlag(new CreateFlagDto("isSiaUser "));
                        Mono<ReadPrivilegeDto> adminPrivilegeMono = service.createPrivilege(new CreatePrivilegeDto("admin"));

                        // Ждём subRootNode, флаг и привилегию
                        return Mono.zip(subRootNodeMono, isSiaUserFlagMono, adminPrivilegeMono)
                                .flatMap(tuple -> {
                                    ReadNodeDto subRootNode = tuple.getT1();
                                    ReadFlagDto isSiaUserFlag = tuple.getT2();
                                    ReadPrivilegeDto adminPrivilege = tuple.getT3();

                                    // Создаём пользователя с нужными параметрами
                                    return service.createUser (new CreateUserDto(
                                            "root-admin",
                                            "root-admin",
                                            true,
                                            null,
                                            null,
                                            false,
                                            null,
                                            null,
                                            Map.of(isSiaUserFlag.id(), false),
                                            null,
                                            null,
                                            List.of(namespace.id()),
                                            List.of(adminPrivilege.id()),
                                            List.of(rootNode.id(), subRootNode.id())
                                    ));
                                }).flatMap(readUserDto -> {
                                    // Аутентификация пользователя и возврат токена
                                    return authenticateUser (new AuthenticateUserDto(
                                            readUserDto.username(),
                                            "root-admin",
                                            List.of(namespace.title())
                                    ));
                                });
                    });
                })
                // Возвращаем успешный ответ с токеном
                .map(token -> token)
                .onErrorMap(new Function<Throwable, Throwable>() {
                    @Override public Throwable apply(Throwable throwable) {
                        return new DBException("Ошибка инициализации");
                    }
                });
    }




}
