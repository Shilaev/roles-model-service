package com.smk.rolesmodelservice.interfaces.authentication;

import com.smk.rolesmodelservice.configuration.PasswordEncoder;
import com.smk.rolesmodelservice.dto.Jwt.JwtDto;
import com.smk.rolesmodelservice.dto.roles_model.User.AuthenticationDto;
import com.smk.rolesmodelservice.repository.roles_model.UserRepository;
import com.smk.rolesmodelservice.service.JwtMarshallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
public class UsernamePasswordAuthenticationStrategy implements AuthenticationStrategy {
    @Value("${spring.expires_jwt_after_hours}")
    private int expiresAfterJwtHours;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JwtMarshallerService jwtMarshallerService;

    @Override public Mono<String> authenticate(AuthenticationDto authDto) {
        return userRepository.readUserOnlyByUsername(authDto.username())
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
                                        authDto.namespaceIds(),
                                        ZonedDateTime.now(),
                                        ZonedDateTime.now().plus(expiresAfterJwtHours, ChronoUnit.HOURS)
                                ));
                            });
                });
    }
}
