package com.smk.rolesmodelservice.api;

import com.smk.rolesmodelservice.data.roles_model.Node;
import com.smk.rolesmodelservice.data.roles_model.Privilege;
import com.smk.rolesmodelservice.data.roles_model.Service;
import com.smk.rolesmodelservice.data.roles_model.User;
import com.smk.rolesmodelservice.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple3;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("roles-model")
@RequiredArgsConstructor
public class RolesModelController {
    private final R2dbcEntityTemplate template;

    // add privilege to user
    // add user flags, user situation data, user library data

//    @PostMapping("create-services")
//    private ResponseEntity<Flux<Service>> createServices(@Valid @RequestBody List<ServiceDto> serviceDtoList) {
//        Flux<Service> createdServices = Flux.fromIterable(serviceDtoList)
//                .flatMap(serviceDto -> template.insert(Service.class)
//                        .using(new Service(
//                                UUID.randomUUID(),
//                                serviceDto.title(),
//                                serviceDto.description())
//                        )
//                );
//        return ResponseEntity.status(HttpStatus.CREATED).body(createdServices);
//    }
//
//    @PostMapping("create-privileges")
//    private ResponseEntity<Flux<Privilege>> createPrivileges(@Valid @RequestBody List<PrivilegeDto> privilegeDtoList) {
//        Flux<Privilege> createdPrivileges = Flux.fromIterable(privilegeDtoList)
//                .flatMap(privilegeDto -> template.insert(Privilege.class)
//                        .using(new Privilege(
//                                UUID.randomUUID(),
//                                privilegeDto.title()
//                        ))
//                );
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(createdPrivileges);
//    }
//
//    @PostMapping("create-nodes")
//    private ResponseEntity<Flux<Node>> createNodes(@Valid @RequestBody List<NodeDto> nodeDtoList) {
//        Flux<Node> createdNodes = Flux.fromIterable(nodeDtoList)
//                .flatMap(nodeDto -> template.insert(Node.class)
//                        .using(new Node(
//                                        UUID.randomUUID(),
//                                        nodeDto.title(),
//                                        nodeDto.type(),
//                                        nodeDto.parentId(),
//                                        nodeDto.path()
//                                )
//                        )
//                );
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(createdNodes);
//    }
//
//    @PostMapping("create-users")
//    private ResponseEntity<Flux<User>> createUsers(@Valid @RequestBody List<UserDto> userDtoList) {
//        // Проходимся по списку userDtoList
//        Flux<User> createdUsers = Flux.fromIterable(userDtoList)
//                .flatMap(userDto -> {
//                            // На основе каждого dto в списке создаем нового пользователя
//                            User userToSave = new User(
//                                    UUID.randomUUID(),
//                                    userDto.username(),
//                                    userDto.password(),
//                                    userDto.isEnabled(),
//                                    userDto.disabledReason(),
//                                    userDto.disabledAt(),
//                                    userDto.isBlocked(),
//                                    userDto.blockedReason(),
//                                    userDto.blockedAt(),
//                                    userDto.userFlagId(),
//                                    userDto.situationDataId(),
//                                    userDto.libraryDataId()
//                            );
//
//                            // Сохраняем пользователя в базу
//                            return template.insert(User.class)
//                                    .using(userToSave)
//                                    // Добавляем связку User-Service на основе savedUser
//                                    .flatMap(savedUser -> {
//                                        UserService userService = new UserService(
//                                                savedUser.getId(),
//                                                userDto.serviceId()
//                                        );
//                                        // Сохраняем связку в базу
//                                        return template.insert(UserService.class)
//                                                .using(userService)
//                                                // Дожидаемся создания связки и возвращаем сохраненного пользователя
//                                                .then(Mono.just(savedUser));
//                                    });
//
//                        }
//                );
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(createdUsers);
//    }
//
//    @PostMapping("create-users-inside-node")
//    private ResponseEntity<Flux<User>> createUsersInsideNode(@Valid @RequestBody UserInsideNodeDto userInsideNodeDto) {
//        // Проходимся по списку userDtoList внутри userInsideNodeDto
//        Flux<User> createdUsers = Flux.fromIterable(userInsideNodeDto.userDtoList())
//                .flatMap(userDto -> {
//                    // На основе каждого dto в списке создаем нового пользователя
//                    return template.insert(User.class)
//                            .using(new User(
//                                    UUID.randomUUID(),
//                                    userDto.username(),
//                                    userDto.password(),
//                                    userDto.isEnabled(),
//                                    userDto.disabledReason(),
//                                    userDto.disabledAt(),
//                                    userDto.isBlocked(),
//                                    userDto.blockedReason(),
//                                    userDto.blockedAt(),
//                                    userDto.userFlagId(),
//                                    userDto.situationDataId(),
//                                    userDto.libraryDataId()
//                            ))
//                            .flatMap(savedUser -> {
//                                        // Добавляем связку User-Service на основе savedUser
//                                        UserService userServiceToSave = new UserService(
//                                                savedUser.getId(),
//                                                userDto.serviceId()
//                                        );
//                                        // Добавляем связку User-Node на основе savedUser
//                                        UserNode userNodeToSave = new UserNode(
//                                                savedUser.getId(),
//                                                userInsideNodeDto.nodeId()
//                                        );
//
//                                        // Параллельно сохраняем все связки и возвращаем пользователя
//                                        return Mono.zip(
//                                                template.insert(UserService.class).using(userServiceToSave),
//                                                template.insert(UserNode.class).using(userNodeToSave),
//                                                Mono.just(savedUser)
//                                        ).map(Tuple3::getT3);
//                                    }
//                            );
//                });
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(createdUsers);
//    }

}
