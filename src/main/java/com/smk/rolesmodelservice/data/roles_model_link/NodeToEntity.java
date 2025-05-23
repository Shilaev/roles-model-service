package com.smk.rolesmodelservice.data.roles_model_link;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "nodes_entities", schema = "roles_model_link")
public class NodeToEntity {
    @Column("node_id")   private UUID nodeId;
    @Column("entity_id") private UUID entityId;
}
