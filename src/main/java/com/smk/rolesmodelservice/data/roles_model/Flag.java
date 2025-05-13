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

@Table(name = "flags", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class Flag implements Persistable<UUID> {
    @Id private UUID id;
    @Column("title")         private String  title;
    @Column("boolean_value") private Boolean booleanValue;

    @Transient @JsonIgnore
    private boolean isNew = false;

    @Override public boolean isNew() {
        return isNew;
    }

    public Flag(String title, Boolean booleanValue, boolean isNew) {
        this.isNew = true;
        this.id = UUID.randomUUID();
        this.title = title;
        this.booleanValue = booleanValue;
    }

    public Flag(UUID id, String title, Boolean booleanValue) {
        this.id = id;
        this.title = title;
        this.booleanValue = booleanValue;
    }
}
