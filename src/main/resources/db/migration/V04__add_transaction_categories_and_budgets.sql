alter table transactions
    add column category varchar(30) not null default 'OTHER';

alter table transactions
    add constraint ck_transactions_category check (category in (
        'SALARY', 'FREELANCE', 'HOUSING', 'FOOD', 'TRANSPORTATION',
        'UTILITIES', 'HEALTHCARE', 'ENTERTAINMENT', 'SHOPPING',
        'EDUCATION', 'TRAVEL', 'OTHER'
    ));

create table budgets(
    id bigint generated always as identity,
    month date not null,
    category varchar(30) not null,
    amount decimal(17, 2) not null,
    created_at timestamptz not null default current_timestamp,
    updated_at timestamptz not null default current_timestamp,
    bank_account_id bigint not null,
    constraint pk_budgets_id primary key (id),
    constraint fk_budgets_bank_accounts foreign key (bank_account_id)
        references bank_accounts (id) on delete cascade,
    constraint uq_budgets_account_month_category unique (bank_account_id, month, category),
    constraint ck_budgets_amount_positive check (amount > 0),
    constraint ck_budgets_month_first_day check (month = date_trunc('month', month)::date),
    constraint ck_budgets_category check (category in (
        'SALARY', 'FREELANCE', 'HOUSING', 'FOOD', 'TRANSPORTATION',
        'UTILITIES', 'HEALTHCARE', 'ENTERTAINMENT', 'SHOPPING',
        'EDUCATION', 'TRAVEL', 'OTHER'
    ))
);

create index ix_budgets_bank_account_id_month
    on budgets (bank_account_id, month);
