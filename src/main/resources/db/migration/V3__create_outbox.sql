create table customer_events (
                               id bigserial primary key,

                               event_id uuid not null,
                               topic varchar(255) not null,
                               message_key varchar(255),
                               payload text not null,
                               headers text,

                               status varchar(20) not null,          -- PENDING / SENT / FAILED
                               attempts int not null default 0,

                               created_at timestamptz not null default now(),
                               available_at timestamptz not null default now(),
                               sent_at timestamptz
);

create unique index uk_outbox_event_id on outbox_events(event_id);
create index idx_outbox_status_available on outbox_events(status, available_at, created_at);
