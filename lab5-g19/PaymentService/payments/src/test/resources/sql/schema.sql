
create table orders
(
    id                   uuid             not null
        primary key,
    state                varchar(50)      not null,
    reservation_id       uuid             not null,
    created_at           timestamp        not null,
    paypal_order_id      varchar(255)     not null,
    currency             varchar(10)      not null,
    amount               double precision not null,
    idempotency_key      varchar(255)
        constraint uk_orders_idempotency_key
            unique,
    paypal_approval_link varchar(255)     not null
);



create table outbox_event
(
    id             uuid         not null
        primary key,
    aggregate_id   uuid         not null,
    aggregate_type varchar(255) not null,
    type           varchar(255) not null,
    payload        text         not null,
    created_at     timestamp    not null,
    processed      boolean default false
);



