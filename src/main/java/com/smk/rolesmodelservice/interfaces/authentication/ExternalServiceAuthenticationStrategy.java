package com.smk.rolesmodelservice.interfaces.authentication;

import com.smk.rolesmodelservice.dto.roles_model.User.AuthenticationDto;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class ExternalServiceAuthenticationStrategy implements AuthenticationStrategy {
    @Override public Mono<String> authenticate(AuthenticationDto dto) {
        // Сюда можно поместить код аутентификации если требуется аутентентификация
        // external service success code
        return null;
    }
}
