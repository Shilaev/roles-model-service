package com.smk.rolesmodelservice.api;

import com.smk.rolesmodelservice.data.roles_model.user.User;
import com.smk.rolesmodelservice.dto.CreateUserDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("data")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TestApi {
    private final R2dbcEntityTemplate template;

    // create service
    // create privileges
    // create node (optional)
    // create user (inside node)
    // create user (inside service)
    // add privilege to user
    // add user flags, user situation data, user library data

    @PostMapping("create-users")
    public ResponseEntity<Flux<User>> createUsers(@Valid @RequestBody List<CreateUserDto> createUserDtoList) {
        Flux<User> createdUsers = Flux.fromIterable(createUserDtoList)
                .flatMap(createUserDto ->
                        template.insert(User.class).using(new User(
                                UUID.randomUUID(),
                                createUserDto.username(),
                                createUserDto.password(),
                                createUserDto.isEnabled(),
                                createUserDto.disabledReason(),
                                createUserDto.disabledAt(),
                                createUserDto.isBlocked(),
                                createUserDto.blockedReason(),
                                createUserDto.blockedAt())
                        )
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(createdUsers);
    }

}
