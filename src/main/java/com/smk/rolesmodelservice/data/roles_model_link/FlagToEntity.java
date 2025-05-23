package com.smk.rolesmodelservice.data.roles_model_link;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "flags_entities", schema = "roles_model_link")
public class FlagToEntity {
    @Column("flag_id")   private UUID flagId;
    @Column("entity_id") private UUID entityId;
}
