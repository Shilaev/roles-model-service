package com.smk.rolesmodelservice.repository.roles_model;

import com.smk.rolesmodelservice.data.roles_model.User;
import com.smk.rolesmodelservice.dto.roles_model.LibraryData.ReadLibraryDataDto;
import com.smk.rolesmodelservice.dto.roles_model.Namespace.ReadNamespaceDto;
import com.smk.rolesmodelservice.dto.roles_model.Node.ReadNodeDto;
import com.smk.rolesmodelservice.dto.roles_model.Privilege.ReadPrivilegeDto;
import com.smk.rolesmodelservice.dto.roles_model.SituationData.ReadSituationDataDto;
import com.smk.rolesmodelservice.dto.roles_model.User.ReadUserOnlyDto;
import com.smk.rolesmodelservice.dto.roles_model_link.FlagToEntity.ReadFlagToEntityDto;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserRepository extends R2dbcRepository<User, UUID> {
    Mono<ReadUserOnlyDto> readUserOnlyById(UUID id);

    Mono<ReadUserOnlyDto> readUserOnlyByUsername(String username);

    @Query("SELECT * FROM roles_model.users f WHERE f.id IN (:ids)")
    Flux<ReadUserOnlyDto> readUserOnlyById(List<UUID> ids);

    @Query("""
            SELECT *
            FROM roles_model_link.flags_entities fe
            JOIN roles_model.users usr ON usr.id = fe.entity_id
            WHERE usr.id = :id
            """)
    Flux<ReadFlagToEntityDto> readUserFlags(UUID id);

    @Query("""
            SELECT *
            FROM roles_model.situation_data situationData
            JOIN roles_model_link.situation_data_entities sd ON sd.situation_data_id = situationData.id
            JOIN roles_model.users usr ON usr.id = sd.entity_id
            WHERE usr.id = :id
            """)
    Flux<ReadSituationDataDto> readSituationDataByUserId(UUID id);

    @Query("""
            SELECT *
            FROM roles_model.library_data libraryData
            JOIN roles_model_link.library_data_entities le ON le.library_data_id = libraryData.id
            JOIN roles_model.users usr ON usr.id = le.entity_id
            WHERE usr.id = :id
            """)
    Flux<ReadLibraryDataDto> readLibraryDataByUserId(UUID id);

    @Query("""
            SELECT *
            FROM roles_model.namespaces ns
            JOIN roles_model_link.namespaces_entities ne ON ne.namespace_id = ns.id
            JOIN roles_model.users usr ON usr.id = ne.entity_id
            WHERE usr.id = :id
            """)
    Flux<ReadNamespaceDto> readNamespacesByUserId(UUID id);

    @Query("""
            SELECT *
            FROM roles_model.privileges priv
            JOIN roles_model_link.privileges_entities pe ON pe.privilege_id = priv.id
            JOIN roles_model.users usr ON usr.id = pe.entity_id
            WHERE usr.id = :id
            """)
    Flux<ReadPrivilegeDto> readPrivilegesByUserId(UUID id);

    @Query("""
            SELECT *
            FROM roles_model.privileges priv
            JOIN roles_model_link.privileges_entities pe ON pe.privilege_id = priv.id
            JOIN roles_model.users usr ON usr.id = pe.entity_id
            JOIN roles_model.nodes n ON n.id = pe.entity_id
            WHERE usr.id = :id
            """)
    Flux<ReadPrivilegeDto> readUserAndNodePrivilegesByUserId(UUID id);

    @Query("""
            SELECT *
            FROM roles_model.nodes n
            JOIN roles_model_link.nodes_entities ne ON ne.node_id = n.id
            JOIN roles_model.users usr ON usr.id = ne.entity_id
            WHERE usr.id = :id
            """)
    Flux<ReadNodeDto> readNodesByUserId(UUID id);
}
