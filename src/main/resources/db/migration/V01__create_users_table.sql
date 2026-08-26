create table users(
    id bigint generated always as identity,
    email varchar(256) not null,
    password_hash varchar(255) not null,
    first_name varchar(255) not null,
    last_name varchar(255) not null,
    role varchar(20) not null default 'USER',
    created_at timestamptz not null default current_timestamp,
    updated_at timestamptz not null default current_timestamp,
    deleted_at timestamptz null,
    constraint pk_users_id primary key (id),
    constraint uq_users_email unique (email),
    constraint ck_users_role_valid check (role in ('ADMIN', 'USER'))
);