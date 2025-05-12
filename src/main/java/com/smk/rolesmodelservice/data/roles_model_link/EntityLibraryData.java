package com.smk.rolesmodelservice.data.roles_model_link;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "entities_library_data", schema = "roles_model_link")
public class EntityLibraryData {
    @Column("entity_id")       private UUID entityId;
    @Column("library_data_id") private UUID libraryDataId;
}
