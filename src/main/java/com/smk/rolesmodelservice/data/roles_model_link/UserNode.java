package com.smk.rolesmodelservice.data.roles_model_link;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "users_nodes", schema = "roles_model_link")
@Data @NoArgsConstructor @AllArgsConstructor
public class UserNode {
    @Column("user_id") private UUID userId;
    @Column("node_id") private UUID nodeId;
}

