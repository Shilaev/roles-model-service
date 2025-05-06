package com.smk.rolesmodelservice.data.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.ZonedDateTime;
import java.util.UUID;

@Table(name = "user", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class User {
    @Id
    private UUID id;
    private String username;
    private String password;

    private Boolean is_enable;
    private String disabled_reason;
    private ZonedDateTime disabled_date;

    private Boolean is_blocked;
    private String blocked_reason;
    private ZonedDateTime blocked_date;
}
