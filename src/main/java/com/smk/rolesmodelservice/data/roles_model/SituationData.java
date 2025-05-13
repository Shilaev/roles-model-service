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

@Table(name = "situation_data", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class SituationData implements Persistable<UUID> {
    @Id private UUID id;
    @Column("title")         private String title;
    @Column("varchar_value") private String varcharValue;
    @Column("int_value")     private int    intValue;

    @Transient @JsonIgnore
    private boolean isNew = false;

    @Override public boolean isNew() {
        return isNew;
    }

    public SituationData(String title, String varcharValue, int intValue) {
        this.isNew = true;
        this.id = UUID.randomUUID();
        this.title = title;
        this.varcharValue = varcharValue;
        this.intValue = intValue;
    }

    public SituationData(UUID id, String title, String varcharValue, int intValue) {
        this.id = id;
        this.title = title;
        this.varcharValue = varcharValue;
        this.intValue = intValue;
    }
}
