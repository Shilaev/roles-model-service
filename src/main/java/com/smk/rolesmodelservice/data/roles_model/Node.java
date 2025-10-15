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

@Table(name = "nodes", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class Node implements Persistable<UUID> {
    @Id private UUID id;
    @Column("title") private String title;
    @Column("type") private String type;
    @Column("parent_id") private UUID parentId;
    @Column("path") private String path;
    @Column("namespace_id") private UUID namespaceId;

    @Transient @JsonIgnore
    private boolean isNew = false;

    @Override public boolean isNew() {
        return isNew;
    }

    public Node(String title, String type, UUID parentId, String path, UUID namespaceId) {
        this.isNew = true;
        this.id = UUID.randomUUID();
        this.title = title;
        this.type = type;
        this.parentId = parentId;
        this.path = path;
        this.namespaceId = namespaceId;
    }

    public Node(UUID id, String title, String type, UUID parentId, String path, Boolean isNew, UUID namespaceId) {
        this.isNew = isNew;
        this.id = id;
        this.title = title;
        this.type = type;
        this.parentId = parentId;
        this.path = path;
        this.namespaceId = namespaceId;
    }

    public Node(UUID id, String title, String type, UUID parentId, String path, UUID namespaceId) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.parentId = parentId;
        this.path = path;
        this.namespaceId = namespaceId;
    }
}
