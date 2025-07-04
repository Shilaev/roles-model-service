package com.smk.rolesmodelservice.api;

import com.smk.rolesmodelservice.dto.roles_model.Namespace.CreateNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.CreatePrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.User.AuthenticateUserDto;
import com.smk.rolesmodelservice.dto.roles_model.User.CreateUserDto;
import com.smk.rolesmodelservice.dto.roles_model.User.ReadUserDto;
import com.smk.rolesmodelservice.service.RolesModelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("roles-model")
@RequiredArgsConstructor
public class RolesModelController {

    private final RolesModelService service;

    @PostMapping("register/namespace")
    private ResponseEntity<Mono<ReadNamespaceDto>> registrateNamespace(@Valid @RequestBody CreateNamespaceDto dto) {
        return ResponseEntity.ok(service.createNamespace(dto));
    }

    @PostMapping("register/privilege")
    private ResponseEntity<Mono<ReadPrivilegeDto>> privilegeNamespace(@Valid @RequestBody CreatePrivilegeDto dto) {
        return ResponseEntity.ok(service.createPrivilege(dto));
    }

    @PostMapping("register/user")
    private ResponseEntity<Mono<ReadUserDto>> registrateNamespace(@Valid @RequestBody CreateUserDto dto) {
        return ResponseEntity.ok(service.createUser(dto));
    }

    @PostMapping("auth/authenticate")
    private ResponseEntity<Mono<String>> authenticateUser(@Valid @RequestBody AuthenticateUserDto dto) {
        return ResponseEntity.ok(service.authenticateUser(dto)); // отдаст JWT
    }
}
