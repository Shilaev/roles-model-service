package com.smk.rolesmodelservice.data.roles_model_link;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "services_privileges", schema = "roles_model_link")
@Data @NoArgsConstructor @AllArgsConstructor
public class ServicePrivilege {
    @Column("service_id")   private UUID serviceId;
    @Column("privilege_id") private UUID privilegeId;
}
