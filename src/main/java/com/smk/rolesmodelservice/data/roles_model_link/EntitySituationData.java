package com.smk.rolesmodelservice.data.roles_model_link;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "entities_situation_data", schema = "roles_model_link")
public class EntitySituationData {
    @Column("entity_id")           private UUID entityId;
    @Column("situation_data_id")   private UUID situationDataId;
}
