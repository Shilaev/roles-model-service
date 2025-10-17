package com.smk.rolesmodelservice.interfaces.authentication;

import com.smk.rolesmodelservice.dto.roles_model.User.AuthenticationDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class UsernamePasswordAndExternalServiceAuthenticationStrategy implements AuthenticationStrategy {
    @Override public Mono<String> authenticate(AuthenticationDto dto) {
        // Сначала roles-model-service проверяет его по своим базам, затем проверяет другой сервис
        return null;
    }
}
