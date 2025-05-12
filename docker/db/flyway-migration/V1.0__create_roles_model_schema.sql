create schema if not exists roles_model;

-- основная таблица пользователей с обязательными данными
create table roles_model.users
(
    id              uuid primary key,
    username        varchar(60) not null,
    password        varchar(60) not null,

    is_enabled      boolean default true,
    disabled_reason varchar(200),
    disabled_at     timestamp with time zone,

    is_blocked      boolean default false,
    blocked_reason  varchar(200),
    blocked_at      timestamp with time zone
);

-- таблица для хранения булевых флагов, используемых для фильтрации пользователей
create table roles_model.user_flags
(
    flag_name      varchar(30) not null,
    flag_value     boolean,
    user_id        uuid,
    foreign key (user_id) references roles_model.users (id) on delete cascade
);

-- таблица для хранения дополнительной информации о пользователях в формате jsonb
create table roles_model.user_library_data
(
    library_data jsonb,
    user_id      uuid,
    foreign key (user_id) references roles_model.users (id) on delete cascade
);

-- таблица для хранения часто используемых данных о пользователях
create table roles_model.user_situation_data
(
    situation_name  varchar(30) not null,
    string_value    varchar(200),
    integer_value   int,
    user_id         uuid,
    foreign key (user_id) references roles_model.users (id) on delete cascade
);

-- таблица для хранения кастомных контейнеров (нод) для пользователей
create table roles_model.nodes
(
    id        uuid primary key,
    title     varchar(30),
    type      varchar(200),
    parent_id uuid,
    path      varchar(600)
);

-- таблица для хранения привилегий, определяющих доступ пользователей
create table roles_model.privileges
(
    id    uuid primary key,
    title varchar(30)
);

-- таблица для хранения приложений, использующих roles-model-service
create table roles_model.services
(
    id          uuid primary key,
    title       varchar(30),
    description text
);