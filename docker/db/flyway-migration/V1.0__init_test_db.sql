create schema if not exists roles_model;

-- создание таблицы users
set time zone 'UTC';
create table if not exists roles_model.users
(
    id              uuid primary key
);

