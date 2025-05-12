create schema if not exists roles_model_link;

-- таблица связка node и service
create table roles_model_link.nodes_services
(
    node_id    uuid,
    service_id uuid
);

-- таблица связка privilege и service
create table roles_model_link.privileges_services
(
    service_id   uuid,
    privilege_id uuid
);

-- таблица связка user и node
create table roles_model_link.users_nodes
(
    user_id uuid,
    node_id uuid
);

-- таблица связка user и privilege
create table roles_model_link.users_privileges
(
    user_id      uuid,
    privilege_id uuid
);

-- таблица связка user и service
create table roles_model_link.users_services
(
    user_id    uuid,
    service_id uuid
);