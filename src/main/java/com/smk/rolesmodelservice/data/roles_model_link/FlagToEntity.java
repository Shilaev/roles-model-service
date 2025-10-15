package com.smk.rolesmodelservice.data.roles_model_link;

import com.smk.rolesmodelservice.data.DBEntityType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "flags_entities", schema = "roles_model_link")
@Data @NoArgsConstructor @AllArgsConstructor
public class FlagToEntity {
    @Column("flag_id") private UUID flagId;
    @Column("entity_id") private UUID entityId;
    @Column("boolean_value") private Boolean booleanValue;
    @Column("entity_type") private DBEntityType DBEntityType;
}
