package com.smk.rolesmodelservice.data.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "user_situation_data", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class UserSituationData {
    @Id
    private UUID id;
    private String title;
    private String varcharValue;
    private int intValue;
    private UUID userId;
}
