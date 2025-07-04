package com.smk.rolesmodelservice.repository.roles_model;

import com.smk.rolesmodelservice.data.roles_model.Privilege;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegeDto;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Repository
public interface PrivilegeRepository extends R2dbcRepository<Privilege, UUID> {
    Mono<ReadPrivilegeDto> readPrivilegeById(UUID id);

    Mono<ReadPrivilegeDto> readPrivilegeByTitle(String title);

    @Query("SELECT * FROM roles_model.privileges f WHERE f.id IN (:ids)")
    Flux<ReadPrivilegeDto> readPrivilegesById(List<UUID> ids);
}
