INSERT INTO pricing_entity (id, cost_per_day)
VALUES ('fbe8eae2-2c8e-4c70-9dd1-cf27f1be6b09', 50.0);

INSERT INTO model (id, model, manufacturer, model_year, segment, number_of_doors, seating_capacity, luggage_capacity, category, pricing_id)
VALUES (
           '4c26aaae-cdd5-4371-94fa-76a1f6ef24a6',
           'Civic',
           'Honda',
           2022,
           'COMPACT',
           4,
           5,
           300,
           'BASIC',
           'fbe8eae2-2c8e-4c70-9dd1-cf27f1be6b09'
       );