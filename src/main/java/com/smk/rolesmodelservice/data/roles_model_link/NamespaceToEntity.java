package com.smk.rolesmodelservice.data.roles_model_link;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "namespaces_entities", schema = "roles_model_link")
public class NamespaceToEntity {
    @Column("namespace_id") private UUID namespaceId;
    @Column("entity_id")    private UUID entityId;
}
