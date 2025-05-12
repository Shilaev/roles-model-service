package com.smk.rolesmodelservice.data.roles_model_link;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "entities_users", schema = "roles_model_link")
public class EntityUser {
    @Column("entity_id") private UUID entityId;
    @Column("user_id")   private UUID userId;
}
