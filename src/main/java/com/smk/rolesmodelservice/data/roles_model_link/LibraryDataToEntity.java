package com.smk.rolesmodelservice.data.roles_model_link;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "library_data_entities", schema = "roles_model_link")
public class LibraryDataToEntity {
    @Column("library_data_id") private UUID libraryDataId;
    @Column("entity_id")       private UUID entityId;
}
