create table users (
    id uuid primary key,
    email varchar(255) not null unique,
    password varchar(255) not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

alter table jobs
    add column user_id uuid not null;

alter table jobs
    add constraint fk_jobs_user
        foreign key (user_id)
        references users (id);

create index idx_jobs_user_id
    on jobs (user_id);
