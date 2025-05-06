package com.smk.rolesmodelservice.data.roles_model_link;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "users_services", schema = "roles_model_link")
@Data @NoArgsConstructor @AllArgsConstructor
public class UserService {
    @Column("user_id")    private UUID userId;
    @Column("service_id") private UUID serviceId;
}
