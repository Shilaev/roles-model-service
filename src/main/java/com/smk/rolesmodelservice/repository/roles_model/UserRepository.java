package com.smk.rolesmodelservice.repository.roles_model;

import com.smk.rolesmodelservice.data.roles_model.Privilege;
import com.smk.rolesmodelservice.data.roles_model.User;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.User.ReadUserDto;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserRepository extends R2dbcRepository<User, UUID> {
    Mono<ReadUserDto> readUserById(UUID id);

    Mono<ReadUserDto> readUserByUsername(String username);

    @Query("SELECT * FROM roles_model.users f WHERE f.id IN (:ids)")
    Flux<ReadNamespaceDto> readUsersById(List<UUID> ids);

    @Query("SELECT * FROM roles_model.privileges priv " +
            "LEFT JOIN roles_model_link.privileges_entities pe ON pe.privilege_id = priv.id " +
            "LEFT JOIN roles_model.users usr ON usr.id = pe.entity_id " +
            "WHERE usr.id = :id")
    Flux<Privilege> readPrivilegesByUserId(UUID id);
}
