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
    path              text,                                            -- Путь к узлу

    flag_id           uuid references roles_model.flags (id),          -- Ссылка на флаг
    situation_data_id uuid references roles_model.situation_data (id), -- Ссылка на ситуативные данные
    library_data_id   uuid references roles_model.library_data (id)    -- Ссылка на библиотечные данные
);

-- Таблица для хранения привилегий, которые могут быть связаны с пользователями
create table roles_model.privileges
(
    id                uuid primary key,                                -- Уникальный идентификатор привилегии
    title             varchar(30) unique,                              -- Название привилегии (уникальное)

    flag_id           uuid references roles_model.flags (id),          -- Ссылка на флаг
    situation_data_id uuid references roles_model.situation_data (id), -- Ссылка на ситуативные данные
    library_data_id   uuid references roles_model.library_data (id)    -- Ссылка на библиотечные данные
);

-- Таблица для хранения сервисов, к которым привязаны пользователи и другие сущности
create table roles_model.services
(
    id                uuid primary key,                                -- Уникальный идентификатор сервиса
    title             varchar(30) unique,                              -- Название сервиса (уникальное)
    description       varchar(300),                                    -- Описание сервиса

    flag_id           uuid references roles_model.flags (id),          -- Ссылка на флаг
    situation_data_id uuid references roles_model.situation_data (id), -- Ссылка на ситуативные данные
    library_data_id   uuid references roles_model.library_data (id)    -- Ссылка на библиотечные данные
);

-- Таблица для хранения базовой информации о пользователях
create table roles_model.users
(
    id                uuid primary key,                                -- Уникальный идентификатор пользователя
    username          varchar(200) unique,                             -- Уникальное имя пользователя
    password          varchar(40),                                     -- Пароль пользователя

    is_enabled        boolean,                                         -- Статус активности пользователя
    disabled_reason   varchar(100),                                    -- Причина отключения пользователя
    disabled_at       timestamp with time zone,                        -- Время отключения пользователя

    is_blocked        boolean,                                         -- Статус блокировки пользователя
    blocked_reason    varchar(100),                                    -- Причина блокировки пользователя
    blocked_at        timestamp with time zone,                        -- Время блокировки пользователя

    flag_id           uuid references roles_model.flags (id),          -- Ссылка на флаг
    situation_data_id uuid references roles_model.situation_data (id), -- Ссылка на ситуативные данные
    library_data_id   uuid references roles_model.library_data (id)    -- Ссылка на библиотечные данные
);

-- Создание схемы для хранения связей между сущностями и флагами
create schema if not exists roles_model_link;

-- Таблица для связывания сущностей с флагами
-- Позволяет различным сущностям иметь флаги, избегая создания множества таблиц ManyToMany
create table roles_model_link.entities_flags
(
    entity_id uuid,  -- Уникальный идентификатор сущности
    flag_id   uuid   -- Уникальный идентификатор флага
);

-- Таблица для связывания сущностей с библиотечными данными
create table roles_model_link.entities_library_data
(
    entity_id       uuid,  -- Уникальный идентификатор сущности
    library_data_id uuid   -- Уникальный идентификатор библиотечных данных
);

-- Таблица для связывания сущностей с сервисами
create table roles_model_link.entities_services
(
    entity_id  uuid,   -- Уникальный идентификатор сущности
    service_id uuid    -- Уникальный идентификатор сервиса
);

-- Таблица для связывания сущностей с ситуативными данными
create table roles_model_link.entities_situation_data
(
    entity_id         uuid,   -- Уникальный идентификатор сущности
    situation_data_id uuid    -- Уникальный идентификатор ситуативных данных
);

-- Таблица для связывания сущностей с пользователями
create table roles_model_link.entities_users
(
    entity_id uuid,  -- Уникальный идентификатор сущности
    user_id   uuid   -- Уникальный идентификатор пользователя
);