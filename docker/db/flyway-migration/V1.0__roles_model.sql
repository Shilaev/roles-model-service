-- Создание схемы для модели ролей
drop schema if exists roles_model cascade;
drop schema if exists roles_model_link cascade;

create schema if not exists roles_model;

-- Таблица для хранения флагов, которые могут использоваться для фильтрации сущностей
create table roles_model.flags
(
    id           uuid primary key,   -- Уникальный идентификатор флага
    title        varchar(30) unique, -- Название флага (уникальное)
    namespace_id uuid                -- неймспейс, к которому привязан флаг
);

-- Таблица для хранения ситуативных данных, таких как текстовые или числовые значения
create table roles_model.situation_data
(
    id              uuid primary key,         -- Уникальный идентификатор ситуативных данных
    title           varchar(30),              -- Название данных
    text_value      text,                     -- Большое текстовое значение
    varchar_value   varchar(300),             -- Строковое значение
    int_value       int,                      -- Целочисленное значение
    timestamp_value timestamp with time zone, -- Временная метка
    float_value     double precision,         -- Значение с плавающей точкой
    uuid_value      uuid,                     -- UUID значение
    namespace_id    uuid                      -- неймспейс, к которому привязаны ситуативные данные
);

-- Таблица для хранения библиотечных данных, которые используются реже и хранятся в формате JSON
create table roles_model.library_data
(
    id           uuid primary key, -- Уникальный идентификатор библиотечных данных
    title        varchar(300),     -- Наименвоание библиотечных данных
    data         jsonb,            -- Данные в формате JSON
    namespace_id uuid              -- неймспейс, к которому привязан флаг
);

-- Таблица для хранения узлов (ноды), которые представляют собой контейнеры для пользователей
-- Структура данных организована в виде дерева
create table roles_model.nodes
(
    id           uuid primary key,                       -- Уникальный идентификатор узла
    title        varchar(300) unique,                    -- Название узла (уникальное)
    type         varchar(300),                           -- Тип узла
    parent_id    uuid references roles_model.nodes (id), -- Ссылка на родительский узел
    path         text,                                   -- Путь к узлу
    namespace_id uuid                                    -- неймспейс, к которому привязан флаг
);

-- Таблица для хранения привилегий, которые могут быть связаны с пользователями
create table roles_model.privileges
(
    id           uuid primary key,    -- Уникальный идентификатор привилегии
    title        varchar(300) unique, -- Название привилегии (уникальное)
    namespace_id uuid                 -- неймспейс, к которому привязан флаг
);

-- Таблица для хранения сервисов, к которым привязаны пользователи и другие сущности
create table roles_model.namespaces
(
    id          uuid primary key,   -- Уникальный идентификатор сервиса
    title       varchar(30) unique, -- Название сервиса (уникальное)
    description varchar(300)        -- Описание сервиса
);

-- Таблица для хранения базовой информации о пользователях
create table roles_model.users
(
    id                  uuid primary key,         -- Уникальный идентификатор пользователя
    username            varchar(200) unique,      -- Уникальное имя пользователя
    password            varchar(500),             -- Пароль пользователя

    is_enabled          boolean,                  -- Статус активности пользователя
    disabled_reason     varchar(100),             -- Причина отключения пользователя
    disabled_at         timestamp with time zone, -- Время отключения пользователя

    is_blocked          boolean,                  -- Статус блокировки пользователя
    blocked_reason      varchar(100),             -- Причина блокировки пользователя
    blocked_at          timestamp with time zone, -- Время блокировки пользователя
    use_node_privileges boolean
);


-- Создание схемы для хранения связей между сущностями и флагами
create schema if not exists roles_model_link;

-- У сущностей есть такие привилегии
create table roles_model_link.privileges_entities
(
    privilege_id uuid,       -- Уникальный идентификатор привилегии
    entity_id    uuid,       -- Уникальный идентификатор сущности
    entity_type  varchar(30) -- тип связанной сущности для быстрого определения
);

create index idx_privileges_entities_entity_id on roles_model_link.privileges_entities (entity_id);

-- У сущностей есть такие флаги для фильтрации
create table roles_model_link.flags_entities
(
    flag_id       uuid,       -- Уникальный идентификатор флага
    entity_id     uuid,       -- Уникальный идентификатор сущности
    boolean_value bool,       -- Значение флага для каждой связки
    entity_type   varchar(30) -- тип связанной сущности для быстрого определения
);

create index idx_flags_entities_entity_id on roles_model_link.flags_entities (entity_id);

-- У сущностей есть такие ситуативные данные для фильтрации
create table roles_model_link.situation_data_entities
(
    situation_data_id uuid,       -- Уникальный идентификатор ситуативных данных
    entity_id         uuid,       -- Уникальный идентификатор сущности
    entity_type       varchar(30) -- тип связанной сущности для быстрого определения
);

create index idx_situation_data_entities_entity_id on roles_model_link.situation_data_entities (entity_id);

-- У сущностей есть такие библиотечные данные
create table roles_model_link.library_data_entities
(
    library_data_id uuid,       -- Уникальный идентификатор библиотечных данных
    entity_id       uuid,       -- Уникальный идентификатор сущности
    entity_type     varchar(30) -- тип связанной сущности для быстрого определения
);

create index idx_library_data_entities_entity_id on roles_model_link.library_data_entities (entity_id);

-- Пространство имен содержит внутри такие сущности
create table roles_model_link.namespaces_entities
(
    namespace_id uuid,       -- Уникальный идентификатор сервиса
    entity_id    uuid,       -- Уникальный идентификатор сущности
    entity_type  varchar(30) -- тип связанной сущности для быстрого определения
);

create index idx_namespaces_entities_entity_id on roles_model_link.namespaces_entities (entity_id);

-- Нода содержит внутри такие сущности
create table roles_model_link.nodes_entities
(
    node_id        uuid,       -- Уникальный идентификатор пользователя
    entity_id      uuid,-- Уникальный идентификатор сущности
    db_entity_type varchar(30) -- тип связанной сущности для быстрого определения
);

create index idx_nodes_entities_entity_id on roles_model_link.nodes_entities (entity_id);