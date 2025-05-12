package com.smk.rolesmodelservice.data.roles_model_link;

import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Table(name = "entities_services", schema = "roles_model_link")
public class EntityService {
    @Column("entity_id")  private UUID entityId;
    @Column("service_id") private UUID serviceId;
}
