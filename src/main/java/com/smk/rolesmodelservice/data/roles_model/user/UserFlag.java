package com.smk.rolesmodelservice.data.roles_model.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "user_flags", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class UserFlag {
    @Id private UUID id;
    @Column("title")         private String title;
    @Column("boolean_value") private Boolean booleanValue;
    @Column("user_id")       private UUID userId;
}
