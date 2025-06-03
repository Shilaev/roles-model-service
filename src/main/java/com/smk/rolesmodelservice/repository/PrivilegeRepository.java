package com.smk.rolesmodelservice.repository;

import com.smk.rolesmodelservice.data.roles_model.Privilege;
import com.smk.rolesmodelservice.dto.PrivilegeDto;
import com.smk.rolesmodelservice.dto.aditional_data.ReadPrivilegesDto;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Repository
public interface PrivilegeRepository extends R2dbcRepository<Privilege, UUID> {
    Mono<PrivilegeDto> readPrivilegeById(UUID id);

    Mono<Privilege> readPrivilegeByTitle(String title);

    Flux<ReadPrivilegesDto> readPrivilegesById(List<UUID> ids);
}
