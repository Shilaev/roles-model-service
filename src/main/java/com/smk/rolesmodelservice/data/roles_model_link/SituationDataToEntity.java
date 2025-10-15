package com.smk.rolesmodelservice.data.roles_model_link;

import com.smk.rolesmodelservice.data.DBEntityType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "situation_data_entities", schema = "roles_model_link")
@Data @NoArgsConstructor @AllArgsConstructor
public class SituationDataToEntity {
    @Column("situation_data_id") private UUID situationDataId;
    @Column("entity_id") private UUID entityId;
    @Column("entity_type") private DBEntityType DBEntityType;
}
