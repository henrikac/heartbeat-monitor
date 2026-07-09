create table jobs (
    id uuid primary key,
    name varchar(100) not null,
    description text,
    interval_minutes integer not null,
    grace_minutes integer not null,
    ping_token varchar(32) not null unique,
    paused boolean not null,
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table job_pings (
    id uuid primary key,
    job_id uuid not null,
    status varchar(50) not null,
    received_at timestamp with time zone not null,

    constraint fk_job_pings_job
        foreign key (job_id)
        references jobs (id)
        on delete cascade
);

create index idx_job_pings_job_id_received_at
    on job_pings (job_id, received_at desc);
