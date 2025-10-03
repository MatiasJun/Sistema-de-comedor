-- Crear tabla users si no existe
CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    apellido VARCHAR(255) NOT NULL,
    domicilio VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    genero VARCHAR(10) NOT NULL,
    edad SMALLINT NOT NULL,
    role VARCHAR(50) NOT NULL
);

-- Insertar 10 usuarios de prueba
INSERT INTO users (username, nombre, apellido, domicilio, password, genero, edad, role) VALUES
('admin@example.com', 'Admin', 'User', 'Calle Falsa 1', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 30, 'ROLE_ADMIN'),
('user1@example.com', 'Juan', 'Perez', 'Calle Falsa 2', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 25, 'ROLE_USER'),
('user2@example.com', 'Maria', 'Gomez', 'Calle Falsa 3', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'F', 28, 'ROLE_USER'),
('user3@example.com', 'Luis', 'Martinez', 'Calle Falsa 4', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 32, 'ROLE_USER'),
('user4@example.com', 'Ana', 'Lopez', 'Calle Falsa 5', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'F', 27, 'ROLE_USER'),
('user5@example.com', 'Carlos', 'Diaz', 'Calle Falsa 6', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 29, 'ROLE_USER'),
('user6@example.com', 'Sofia', 'Fernandez', 'Calle Falsa 7', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'F', 26, 'ROLE_USER'),
('user7@example.com', 'Diego', 'Rojas', 'Calle Falsa 8', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 31, 'ROLE_USER'),
('user8@example.com', 'Laura', 'Vargas', 'Calle Falsa 9', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'F', 24, 'ROLE_USER'),
('user9@example.com', 'Martin', 'Sanchez', 'Calle Falsa 10', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 33, 'ROLE_USER');
