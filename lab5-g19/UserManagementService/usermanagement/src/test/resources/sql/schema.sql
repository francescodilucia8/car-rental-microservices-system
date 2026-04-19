
DROP TABLE IF EXISTS users;

create table users (id uuid not null,
                    eligible boolean not null,
                    email varchar(255) not null,
                    first_name varchar(255) not null,
                    last_name varchar(255) not null,
                    phone_number varchar(255) not null,
                    role varchar(255) not null check (role in ('CUSTOMER','STAFF','FLEET_MANAGER')),
                    primary key (id));

