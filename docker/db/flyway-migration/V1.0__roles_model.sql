-- Создание схемы для модели ролей
create schema if not exists roles_model;

-- Таблица для хранения флагов, которые могут использоваться для фильтрации сущностей
create table roles_model.flags
(
    id            uuid primary key,   -- Уникальный идентификатор флага
    title         varchar(30) unique, -- Название флага (уникальное)
    boolean_value boolean             -- Логическое значение флага
);

-- Таблица для хранения ситуативных данных, таких как текстовые или числовые значения
create table roles_model.situation_data
(
    id            uuid primary key,   -- Уникальный идентификатор ситуативных данных
    title         varchar(30) unique, -- Название данных (уникальное)
    varchar_value varchar(300),       -- Строковое значение
    int_value     int                 -- Целочисленное значение
);

-- Таблица для хранения библиотечных данных, которые используются реже и хранятся в формате JSON
create table roles_model.library_data
(
    id   uuid primary key, -- Уникальный идентификатор библиотечных данных
    data jsonb             -- Данные в формате JSON
);

-- Таблица для хранения узлов (ноды), которые представляют собой контейнеры для пользователей
-- Структура данных организована в виде дерева
create table roles_model.nodes
(
    id                uuid primary key,                                -- Уникальный идентификатор узла
    title             varchar(30) unique,                              -- Название узла (уникальное)
    type              varchar(30),                                     -- Тип узла
    parent_id         uuid references roles_model.nodes (id),          -- Ссылка на родительский узел
    path text                                                          -- Путь к узлу
);

create unique index idx_unique_nodes_path on roles_model.nodes (path);

-- Таблица для хранения привилегий, которые могут быть связаны с пользователями
create table roles_model.privileges
(
    id                uuid primary key,                                -- Уникальный идентификатор привилегии
    title             varchar(30) unique                               -- Название привилегии (уникальное)
);

-- Таблица для хранения сервисов, к которым привязаны пользователи и другие сущности
create table roles_model.namespaces
(
    id                uuid primary key,                                -- Уникальный идентификатор сервиса
    title             varchar(30) unique,                              -- Название сервиса (уникальное)
    description       varchar(300)                                     -- Описание сервиса
);

-- Таблица для хранения базовой информации о пользователях
create table roles_model.users
(
    id                uuid primary key,                                -- Уникальный идентификатор пользователя
    username          varchar(200) unique,                             -- Уникальное имя пользователя
    password          varchar(500),                                     -- Пароль пользователя

    is_enabled        boolean,                                         -- Статус активности пользователя
    disabled_reason   varchar(100),                                    -- Причина отключения пользователя
    disabled_at       timestamp with time zone,                        -- Время отключения пользователя

    is_blocked        boolean,                                         -- Статус блокировки пользователя
    blocked_reason    varchar(100),                                    -- Причина блокировки пользователя
    blocked_at        timestamp with time zone                        -- Время блокировки пользователя
);

-- Создание схемы для хранения связей между сущностями и флагами
create schema if not exists roles_model_link;

-- У сущностей есть такие привилегии
create table roles_model_link.privileges_entities
(
    privilege_id uuid, -- Уникальный идентификатор привилегии
    entity_id    uuid  -- Уникальный идентификатор сущности
);

create index idx_privileges_entities_entity_id on roles_model_link.privileges_entities(entity_id);

-- У сущностей есть такие флаги для фильтрации
create table roles_model_link.flags_entities
(
    flag_id   uuid, -- Уникальный идентификатор флага
    entity_id uuid  -- Уникальный идентификатор сущности
);

create index idx_flags_entities_entity_id on roles_model_link.flags_entities(entity_id);

-- У сущностей есть такие ситуативные данные для фильтрации
create table roles_model_link.situation_data_entities
(
    situation_data_id uuid, -- Уникальный идентификатор ситуативных данных
    entity_id         uuid  -- Уникальный идентификатор сущности
);

create index idx_situation_data_entities_entity_id on roles_model_link.situation_data_entities(entity_id);

-- У сущностей есть такие библиотечные данные
create table roles_model_link.library_data_entities
(
    library_data_id uuid, -- Уникальный идентификатор библиотечных данных
    entity_id       uuid  -- Уникальный идентификатор сущности
);

create index idx_library_data_entities_entity_id on roles_model_link.library_data_entities(entity_id);

-- Пространство имен содержит внутри такие сущности
create table roles_model_link.namespaces_entities
(
    namespace_id uuid, -- Уникальный идентификатор сервиса
    entity_id    uuid  -- Уникальный идентификатор сущности
);

create index idx_namespaces_entities_entity_id on roles_model_link.namespaces_entities(entity_id);

-- Нода содержит внутри такие сущности
create table roles_model_link.nodes_entities
(
    node_id   uuid, -- Уникальный идентификатор пользователя
    entity_id uuid  -- Уникальный идентификатор сущности
);

create index idx_nodes_entities_entity_id on roles_model_link.nodes_entities(entity_id);