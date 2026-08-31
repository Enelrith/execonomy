update users
set email = lower(btrim(email));

alter table users
    drop constraint uq_users_email;

create unique index uq_users_email_normalized
    on users (lower(email));
