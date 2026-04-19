INSERT INTO pricing_entity (id, cost_per_day) VALUES
    ('222e4567-e89b-12d3-a456-426614174000', 50.0);

INSERT INTO model (
    id, model, manufacturer, model_year, segment, number_of_doors,
    seating_capacity, luggage_capacity, category, pricing_id
) VALUES (
             '123e4567-e89b-12d3-a456-426614174000',
             'Civic', 'Honda', 2022, 'COMPACT', 4, 5, 300, 'BASIC',
             '222e4567-e89b-12d3-a456-426614174000'
         );