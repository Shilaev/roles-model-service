package com.smk.rolesmodelservice.data.roles_model_link;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "privileges_entities", schema = "roles_model_link")
public class PrivilegeToEntity {
    @Column("privilege_id") private UUID privilegeId;
    @Column("entity_id") private UUID entityId;
}
