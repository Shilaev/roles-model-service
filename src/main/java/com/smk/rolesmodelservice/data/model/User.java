package com.smk.rolesmodelservice.data.model;

import com.fasterxml.jackson.databind.JsonNode;
import io.r2dbc.postgresql.codec.Json;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "user", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class User {
    @Id
    private UUID id;
    private String username;
    private JsonNode data;
}
