package com.smk.rolesmodelservice.interfaces.authentication;

import com.smk.rolesmodelservice.dto.roles_model.User.AuthenticationDto;
import reactor.core.publisher.Mono;

public interface AuthenticationStrategy {
    Mono<String> authenticate(AuthenticationDto dto);
}
