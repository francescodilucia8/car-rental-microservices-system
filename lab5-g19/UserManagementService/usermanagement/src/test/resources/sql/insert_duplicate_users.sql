-- insert_duplicate_users.sql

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
          '00000000-0000-0000-0000-000000000002',
          'Duplicate',
          'User1',
          'duplicate@example.com',
          '1111111111',
          TRUE,
          'STAFF'
      ),
      (
          '00000000-0000-0000-0000-000000000003',
          'Duplicate',
          'User2',
          'duplicate@example.com',
          '2222222222',
          FALSE,
          'FLEET_MANAGER'
      );
