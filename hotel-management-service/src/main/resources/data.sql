INSERT INTO hotels (name, address)
SELECT 'Отель Центральный', 'Санкт-Петербург, Невский проспект, 1'
WHERE NOT EXISTS (SELECT 1 FROM hotels WHERE name = 'Отель Центральный');

INSERT INTO rooms (hotel_id, number, available, times_booked)
SELECT id, '401', true, 0 FROM hotels WHERE name = 'Отель Центральный';