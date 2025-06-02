package com.smk.rolesmodelservice.service.db;

import com.smk.rolesmodelservice.data.roles_model.User;
import com.smk.rolesmodelservice.dto.JwtDto;
import com.smk.rolesmodelservice.dto.user.AuthenticateUserDto;
import com.smk.rolesmodelservice.dto.user.ReadUserDto;
import com.smk.rolesmodelservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    // Создать пользователя
    // Аутентификация пользователя по username/password
    // Генерация JWT

    // Валидация JWT с помощью yaml файлов

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Mono<User> saveUser(ReadUserDto dto) {
        return userRepository.save(new User(
                dto.username(),
                passwordEncoder.encode(dto.password()),
                dto.isEnabled(),
                dto.disabledReason(),
                dto.disabledAt(),
                dto.isBlocked(),
                dto.blockedReason(),
                dto.blockedAt()
        )).onErrorMap(e -> new RuntimeException("Error saving user", e));
    }

    public Flux<User> saveUsers(List<ReadUserDto> dtoList) {
        return Flux.concat(dtoList.stream()
                        .map(this::saveUser)
                        .toList())
                .onErrorMap(e -> new RuntimeException("Error saving users", e));
    }

    public Mono<ReadUserDto> readUser(UUID id) {
        return userRepository.readUserById(id);
    }

    public Mono<ReadUserDto> readUser(String username) {
        return userRepository.readUserByUsername(username);
    }

    public void authenticate(AuthenticateUserDto authenticateUserDto) {
        ReadUserDto user = readUser(authenticateUserDto.username()).switchIfEmpty(Mono.error(new RuntimeException("Invalid " +
                "username or password"))).block();
        boolean isPasswordCorrect = passwordEncoder.matches(authenticateUserDto.password(), user.username());

//        if (isPasswordCorrect) {
//            generateAuthenticationJwt(user);
//        }

    }

//    private JwtDto generateAuthenticationJwt(ReadUserDto dto) {
//        List<UUID> privileges;
//
//
////        return new JwtDto(
////                dto.id(),
////                dto.username(),
////                dto.privileges(),
////                dto.
////        );
//    }

}
