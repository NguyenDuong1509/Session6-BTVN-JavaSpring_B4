INSERT INTO vehicles (id, license_plate, color, type) VALUES (1, 'ABC-1234', 'RED', 'CAR') ON CONFLICT DO NOTHING;
INSERT INTO zones (id, name, capacity, occupied_spots) VALUES (1, 'Zone 1', 10, 0) ON CONFLICT DO NOTHING;
