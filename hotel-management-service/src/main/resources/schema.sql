DROP TABLE IF EXISTS rooms;
DROP TABLE IF EXISTS hotels;

CREATE TABLE hotels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(500) NOT NULL
);

CREATE TABLE rooms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hotel_id BIGINT NOT NULL,
    number VARCHAR(50) NOT NULL,
    available BOOLEAN DEFAULT TRUE,
    times_booked INT DEFAULT 0,
    FOREIGN KEY (hotel_id) REFERENCES hotels(id) ON DELETE CASCADE
);

INSERT INTO hotels (name, address) VALUES
('Гранд Отель', 'Москва, Красная площадь, 1'),
('Морской курорт', 'Сочи, Пляжная улица, 5'),
('Горный приют', 'Красная Поляна, Горная улица, 10');

INSERT INTO rooms (hotel_id, number, available, times_booked) VALUES
(1, '101', true, 0),
(1, '102', true, 0),
(1, '103', true, 5),
(2, '201', true, 0),
(2, '202', true, 3),
(3, '301', true, 0);