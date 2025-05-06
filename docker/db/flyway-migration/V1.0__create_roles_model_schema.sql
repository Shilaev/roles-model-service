create schema if not exists roles_model;

-- Основная таблица пользователей с обязательными данными
create table roles_model.users
(
    id              uuid primary key,
    username        varchar(60) not null,
    password        varchar(60) not null,

    is_enabled      boolean default true,
    disabled_at     timestamp with time zone,
    disabled_reason varchar(200),

    is_blocked      boolean default false,
    blocked_at      timestamp with time zone,
    blocked_reason  varchar(200)
);

-- Таблица для хранения булевых флагов, используемых для фильтрации
create table roles_model.user_flags
(
    flag_name      varchar(30) not null,
    flag_value     boolean,
    user_id        uuid,
    foreign key (user_id) references roles_model.users (id) on delete cascade
);

-- Таблица для хранения частых данных, обычно используемых в фильтрах
create table roles_model.user_situation_data
(
    situation_name  varchar(30) not null,
    string_value    varchar(200),
    integer_value   int,
    user_id         uuid,
    foreign key (user_id) references roles_model.users (id) on delete cascade
);

-- Таблица для хранения наименее используемых данных, предназначенных только для информации
create table roles_model.user_library_data
(
    library_data jsonb,
    user_id      uuid,
    foreign key (user_id) references roles_model.users (id) on delete cascade
);