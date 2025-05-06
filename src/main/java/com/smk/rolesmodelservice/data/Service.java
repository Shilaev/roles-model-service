package com.smk.rolesmodelservice.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "services", schema = "roles_model")
@Data @NoArgsConstructor @AllArgsConstructor
public class Service {
    @Id private UUID id;
}
