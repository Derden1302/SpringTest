create table customer_events (
                               id bigserial primary key,

                               event_id uuid not null,
                               topic varchar(255) not null,
                               message_key varchar(255),
                               payload text not null,
                               headers text,

                               status varchar(20) not null,          -- PENDING / SENT / FAILED / PROCESSING
                               attempts int not null default 0,

                               created_at timestamptz not null default now(),
                               available_at timestamptz not null default now(),
                               sent_at timestamptz
);
