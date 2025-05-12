package com.smk.rolesmodelservice.data.roles_model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "situation_data", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class SituationData {
    @Id private UUID id;
    @Column("title")         private String title;
    @Column("varchar_value") private String varcharValue;
    @Column("int_value")     private int    intValue;
}
