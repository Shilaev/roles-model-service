package com.smk.rolesmodelservice.data.roles_model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Generated;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "namespaces", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class Namespace implements Persistable<UUID> {
    @Id private UUID id;
    @Column("title")       private String title;
    @Column("description") private String description;

    @Transient @JsonIgnore
    private boolean isNew = false;

    @Override public boolean isNew() {
        return isNew;
    }

    public Namespace(String title, String description) {
        this.isNew = true;
        this.id = UUID.randomUUID();
        this.title = title;
        this.description = description;
    }

    public Namespace(UUID id, String title, String description) {
        this.id = id;
        this.title = title;
        this.description = description;
    }
}
