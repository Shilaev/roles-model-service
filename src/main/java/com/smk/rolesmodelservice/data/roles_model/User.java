package com.smk.rolesmodelservice.data.roles_model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.ZonedDateTime;
import java.util.UUID;

@Table(name = "users", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class User {
    @Id private UUID id;
    @Column("username")        private String username;
    @Column("password")        private String password;

    @Column("is_enabled")      private Boolean isEnabled;
    @Column("disabled_reason") private String disabledReason;
    @Column("disabled_at")     private ZonedDateTime disabledAt;

    @Column("is_blocked")      private Boolean isBlocked;
    @Column("blocked_reason")  private String blockedReason;
    @Column("blocked_at")      private ZonedDateTime blockedAt;

    @Column("flag_id")           UUID flagId;
    @Column("situation_data_id") UUID situationDataId;
    @Column("library_data_id")   UUID libraryDataId;
}
