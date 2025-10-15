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

import java.time.ZonedDateTime;
import java.util.UUID;

@Table(name = "situation_data", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class SituationData implements Persistable<UUID> {
    @Id private UUID id;
    @Column("title") private String title;
    @Column("varchar_value") private String varcharValue;
    @Column("text_value") private String textValue;
    @Column("int_value") private int intValue;
    @Column("timestamp_value") private ZonedDateTime timestampValue;
    @Column("float_value") private float floatValue;
    @Column("uuid_value") private UUID uuidValue;
    @Column("namespace_id") private UUID namespaceId;

    @Transient @JsonIgnore
    private boolean isNew = false;

    @Override public boolean isNew() {
        return isNew;
    }

    public SituationData(String title, String varcharValue, String textValue, int intValue, ZonedDateTime timestampValue,
                         float floatValue, UUID uuidValue, UUID namespaceId) {
        this.isNew = true;
        this.id = UUID.randomUUID();
        this.title = title;
        this.varcharValue = varcharValue;
        this.textValue = textValue;
        this.intValue = intValue;
        this.timestampValue = timestampValue;
        this.floatValue = floatValue;
        this.uuidValue = uuidValue;
        this.namespaceId = namespaceId;
    }

    public SituationData(UUID id, String title, String varcharValue, String textValue, int intValue,
                         ZonedDateTime timestampValue, float floatValue, UUID uuidValue, UUID namespaceId) {
        this.id = id;
        this.title = title;
        this.varcharValue = varcharValue;
        this.textValue = textValue;
        this.intValue = intValue;
        this.timestampValue = timestampValue;
        this.floatValue = floatValue;
        this.uuidValue = uuidValue;
        this.namespaceId = namespaceId;
    }
}
