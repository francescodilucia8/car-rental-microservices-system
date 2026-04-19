-- Model 1
INSERT INTO pricing_entity (id, cost_per_day) VALUES ('00000000-0000-0000-0000-000000000001', 50.0);
INSERT INTO model (id, model, manufacturer, model_year, segment, number_of_doors, seating_capacity, luggage_capacity, category, pricing_id)
VALUES ('00000000-0000-0000-0000-000000000011', 'Civic', 'Honda', 2022, 'COMPACT', 4, 5, 300, 'BASIC', '00000000-0000-0000-0000-000000000001');

-- Model 2
INSERT INTO pricing_entity (id, cost_per_day) VALUES ('00000000-0000-0000-0000-000000000002', 75.0);
INSERT INTO model (id, model, manufacturer, model_year, segment, number_of_doors, seating_capacity, luggage_capacity, category, pricing_id)
VALUES ('00000000-0000-0000-0000-000000000012', 'Accord', 'Honda', 2023, 'SUV', 4, 5, 500, 'LUXURY', '00000000-0000-0000-0000-000000000002');

-- Model 3
INSERT INTO pricing_entity (id, cost_per_day) VALUES ('00000000-0000-0000-0000-000000000003', 60.0);
INSERT INTO model (id, model, manufacturer, model_year, segment, number_of_doors, seating_capacity, luggage_capacity, category, pricing_id)
VALUES ('00000000-0000-0000-0000-000000000013', 'Model S', 'Tesla', 2021, 'SPORTS', 4, 5, 400, 'SPORTS', '00000000-0000-0000-0000-000000000003');