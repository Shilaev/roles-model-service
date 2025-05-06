package com.smk.rolesmodelservice.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "privileges", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class Privilege {
    @Id private UUID id;
}
