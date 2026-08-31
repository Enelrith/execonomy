create table transactions(
    id bigint generated always as identity,
    description varchar(1000) not null,
    counterparty varchar(255) null,
    amount decimal(17, 2) not null,
    type varchar(20) not null,
    occurred_at timestamptz not null,
    created_at timestamptz not null default current_timestamp,
    updated_at timestamptz not null default current_timestamp,
    bank_account_id bigint not null,
    constraint pk_transactions_id primary key (id),
    constraint fk_transactions_bank_accounts foreign key (bank_account_id)
        references bank_accounts (id) on delete cascade,
    constraint ck_transactions_amount_positive check (amount > 0),
    constraint ck_transactions_type check (type in ('INCOME', 'EXPENSE'))
);

create index ix_transactions_bank_account_id_occurred_at_id
    on transactions (bank_account_id, occurred_at desc, id desc);
