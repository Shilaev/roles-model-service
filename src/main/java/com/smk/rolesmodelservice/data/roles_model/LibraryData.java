package com.smk.rolesmodelservice.data.roles_model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "library_data", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class LibraryData implements Persistable<UUID> {
    @Id private UUID id;
    @Column("title") private String title;
    @Column("data") private JsonNode data;
    @Column("namespace_id") private UUID namespaceId;

    @Transient @JsonIgnore
    private boolean isNew = false;

    @Override public boolean isNew() {
        return isNew;
    }

    public LibraryData(String title, JsonNode data, UUID namespaceId) {
        this.isNew = true;
        this.id = UUID.randomUUID();
        this.title = title;
        this.data = data;
        this.namespaceId = namespaceId;
    }

    public LibraryData(UUID id, String title, JsonNode data, UUID namespaceId) {
        this.id = id;
        this.title = title;
        this.data = data;
        this.namespaceId = namespaceId;
    }
}
