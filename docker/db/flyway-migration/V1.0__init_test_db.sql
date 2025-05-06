create schema if not exists roles_model;

-- создание таблицы users
create table if not exists roles_model.user
(
    id       uuid primary key,
    username varchar,
    data     jsonb
);
