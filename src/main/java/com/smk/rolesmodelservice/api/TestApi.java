package com.smk.rolesmodelservice.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smk.rolesmodelservice.data.model.User;
import com.smk.rolesmodelservice.dto.CreateUserDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@RestController
@RequestMapping("data")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TestApi {
    private final R2dbcEntityTemplate template;
    private final ObjectMapper objectMapper;

//    @SneakyThrows
//    @PostMapping(value = "/create-user")
//    private Mono<User> createUser(@Valid @RequestBody CreateUserDto newUser) {
//        User user = new User(
//                UUID.randomUUID(),
//                newUser.username(),
//                newUser.data()
//        );
//
//        return template.insert(User.class)
//                .using(user)
//                .flatMap(Mono::just)
//                .onErrorMap(e -> new RuntimeException("Error saving user: " + e.getMessage()));
//    }
//
//    @GetMapping(value = "/read-users")
//    private Flux<User> readUser() {
//        return template.select(User.class)
//                .all();
//    }

}
