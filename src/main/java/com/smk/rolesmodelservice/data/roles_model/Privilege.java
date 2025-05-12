package com.smk.rolesmodelservice.data.roles_model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "privileges", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class Privilege {
    @Id private UUID id;
    @Column("title") private String title;

    @Column("flag_id")           UUID flagId;
    @Column("situation_data_id") UUID situationDataId;
    @Column("library_data_id")   UUID libraryDataId;
}
