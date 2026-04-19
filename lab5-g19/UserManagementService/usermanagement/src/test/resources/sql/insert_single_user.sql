-- insert_single_user.sql

INSERT INTO users (
    id,
    first_name,
    last_name,
    email,
    phone_number,
    eligible,
    role
) VALUES (
             '00000000-0000-0000-0000-000000000001',
             'Alice',
             'Smith',
             'alice@example.com',
             '1234567890',
             TRUE,
             'CUSTOMER'
         );
