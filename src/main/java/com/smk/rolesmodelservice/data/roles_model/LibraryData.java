package com.smk.rolesmodelservice.data.roles_model;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "library_data", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class LibraryData {
    @Id private UUID id;
    @Column("data") private JsonNode data;
}
