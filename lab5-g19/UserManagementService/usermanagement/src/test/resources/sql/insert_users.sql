-- insert_multiple_users.sql

INSERT INTO users (
    id,
    first_name,
    last_name,
    email,
    phone_number,
    eligible,
    role
) VALUES
      (
          '00000000-0000-0000-0000-000000000011',
          'Mario',
          'Rossi',
          'mario@example.com',
          '1111111111',
          TRUE,
          'CUSTOMER'
      ),
      (
          '00000000-0000-0000-0000-000000000012',
          'Anna',
          'Bianchi',
          'anna@example.com',
          '2222222222',
          FALSE,
          'STAFF'
      ),
      (
          '00000000-0000-0000-0000-000000000013',
          'Luca',
          'Neri',
          'luca@example.com',
          '3333333333',
          TRUE,
          'FLEET_MANAGER'
      );
