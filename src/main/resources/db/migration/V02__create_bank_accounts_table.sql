create table bank_accounts(
    id bigint generated always as identity,
    name varchar(255) not null,
    balance decimal(17, 2) not null default 0,
    currency varchar(3) not null default 'EUR',
    created_at timestamptz not null default current_timestamp,
    updated_at timestamptz not null default current_timestamp,
    deleted_at timestamptz null,
    user_id bigint not null,
    constraint pk_bank_accounts_id primary key (id),
    constraint fk_bank_accounts_users foreign key (user_id) references users(id) on delete cascade,
    constraint ck_bank_accounts_currency_valid check (currency in ('EUR', 'USD'))
);

create unique index uix_bank_accounts_user_id_name on bank_accounts(user_id, lower(name)) where deleted_at is null;