-- =========================
-- Tabla users
-- =========================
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

-- =========================
-- Tabla ingredient
-- =========================
CREATE TABLE IF NOT EXISTS ingredient (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    stock INT NOT NULL
);

INSERT INTO ingredient (id, name, stock) VALUES
(1, 'Lechuga', 50),
(2, 'Tomate', 30),
(3, 'Cebolla', 40),
(4, 'Queso', 20),
(5, 'Carne', 25),
(6, 'Pan', 60),
(7, 'Mayonesa', 15),
(8, 'Mostaza', 10),
(9, 'Pepino', 35),
(10, 'Jamon', 20);

-- =========================
-- Tabla product
-- =========================
CREATE TABLE IF NOT EXISTS product (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    description VARCHAR(255) NOT NULL,
    category VARCHAR(255) NOT NULL,
    price NUMERIC(10,2) NOT NULL,
    stock INT NOT NULL,
    has_ingredients BOOLEAN NOT NULL
);

INSERT INTO product (id, name, description, category, price, stock, has_ingredients) VALUES
(1, 'Hamburguesa Clasica', 'Carne, queso y verduras', 'Comida', 350.0, 15, true),
(2, 'Hamburguesa Doble', 'Doble carne y queso', 'Comida', 450.0, 10, true),
(3, 'Veggie Burger', 'Solo vegetales frescos', 'Comida', 300.0, 12, true),
(4, 'Hot Dog', 'Pan con salchicha y salsas', 'Comida', 200.0, 20, true),
(5, 'Sandwich de Jamon', 'Jamon y queso', 'Comida', 180.0, 25, true),
(6, 'Alfajor', 'Dulce de leche y chocolate', 'Kiosco',100.0, 50, false),
(7, 'Galletitas', 'Varios sabores', 'Kiosco',80.0, 40, false),
(8, 'Papas Fritas', 'Porcion mediana','Comida', 120.0, 30, false),
(9, 'Ensalada Mixta', 'Lechuga, tomate, pepino', 'Comida',250.0, 15, true),
(10, 'Hamburguesa Especial', 'Carne, queso, lechuga, tomate','Comida', 400.0, 8, true);

-- =========================
-- Tabla product_ingredient (join table)
-- =========================
CREATE TABLE IF NOT EXISTS product_ingredient (
    product_id INT NOT NULL,
    ingredient_id INT NOT NULL,
    PRIMARY KEY (product_id, ingredient_id),
    FOREIGN KEY (product_id) REFERENCES product(id),
    FOREIGN KEY (ingredient_id) REFERENCES ingredient(id)
);

-- Relaciones producto ↔ ingrediente
-- Hamburguesa Clasica
INSERT INTO product_ingredient (product_id, ingredient_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6);

-- Hamburguesa Doble
INSERT INTO product_ingredient (product_id, ingredient_id) VALUES
(2,4),(2,5),(2,6);

-- Veggie Burger
INSERT INTO product_ingredient (product_id, ingredient_id) VALUES
(3,1),(3,2),(3,3),(3,6);

-- Hot Dog
INSERT INTO product_ingredient (product_id, ingredient_id) VALUES
(4,6),(4,5),(4,7),(4,8);

-- Sandwich de Jamon
INSERT INTO product_ingredient (product_id, ingredient_id) VALUES
(5,4),(5,10),(5,6);

-- Ensalada Mixta
INSERT INTO product_ingredient (product_id, ingredient_id) VALUES
(9,1),(9,2),(9,9);

-- Hamburguesa Especial
INSERT INTO product_ingredient (product_id, ingredient_id) VALUES
(10,1),(10,2),(10,4),(10,5),(10,6);

-- =========================
-- Tabla combo
-- =========================
CREATE TABLE IF NOT EXISTS combo (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    description TEXT NOT NULL,
    price NUMERIC(10,2) NOT NULL,
    available BOOLEAN NOT NULL
);

-- =========================
-- Tabla combo_product (join table)
-- =========================
CREATE TABLE IF NOT EXISTS combo_product (
    combo_id INT NOT NULL,
    product_id INT NOT NULL,
    PRIMARY KEY (combo_id, product_id),
    FOREIGN KEY (combo_id) REFERENCES combo(id),
    FOREIGN KEY (product_id) REFERENCES product(id)
);

-- =========================
-- Inserciones de combos
-- =========================
INSERT INTO combo (id, name, description, price, available) VALUES
(1, 'Combo Hamburguesa + Papas + Gaseosa', 'Hamburguesa clásica con papas fritas y gaseosa', 800.00, TRUE),
(2, 'Combo Doble Burger + Papas', 'Hamburguesa doble con papas fritas', 950.00, TRUE),
(3, 'Combo Veggie + Ensalada', 'Hamburguesa vegetariana con ensalada fresca', 700.00, TRUE),
(4, 'Combo Hot Dog + Papas + Gaseosa', 'Hot dog con papas fritas y gaseosa', 750.00, TRUE),
(5, 'Combo Milanesa + Puré + Agua', 'Milanesa con puré y agua mineral', 850.00, TRUE);

-- =========================
-- Relaciones combo ↔ producto
-- =========================
INSERT INTO combo_product (combo_id, product_id) VALUES
(1, 1),  -- Hamburguesa Clasica
(1, 8),  -- Papas Fritas
(1, 7),  -- Galletitas (postre simbólico)

(2, 2),  -- Hamburguesa Doble
(2, 8),  -- Papas Fritas

(3, 3),  -- Veggie Burger
(3, 9),  -- Ensalada Mixta

(4, 4),  -- Hot Dog
(4, 8),  -- Papas Fritas

(5, 5),  -- Sandwich de Jamon (simula milanesa)
(5, 9);  -- Ensalada Mixta (simula puré)
