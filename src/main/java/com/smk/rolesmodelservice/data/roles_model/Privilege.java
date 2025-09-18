package com.smk.rolesmodelservice.data.roles_model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "privileges", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class Privilege implements Persistable<UUID> {
    @Id private UUID id;
    @Column("title") private String title;
    @Column("namespace") private UUID namespace;

    @Transient @JsonIgnore
    private boolean isNew = false;

    @Override public boolean isNew() {
        return isNew;
    }

    public Privilege(String title, UUID namespace) {
        this.isNew = true;
        this.id = UUID.randomUUID();
        this.title = title;
        this.namespace = namespace;
    }

    public Privilege(UUID id, String title, UUID namespace) {
        this.id = id;
        this.title = title;
        this.namespace = namespace;
    }
}
