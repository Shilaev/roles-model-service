package com.smk.rolesmodelservice.data.model;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "user_library_data", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class UserLibraryData {
    @Id
    private UUID id;
    private JsonNode data;
    private UUID userId;
}
