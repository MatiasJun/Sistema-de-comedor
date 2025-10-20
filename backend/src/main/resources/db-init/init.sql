-- =========================
-- Tabla users
-- =========================
CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    mail VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    surname VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    gender VARCHAR(10) NOT NULL,
    age SMALLINT NOT NULL,
    role VARCHAR(50) NOT NULL,
    verified BOOLEAN NOT NULL DEFAULT FALSE
);

-- Insertar 10 usuarios de prueba
INSERT INTO users (mail, name, surname, address, password, gender, age, role) VALUES
('admin@example.com', 'Admin', 'User', 'Calle Falsa 1', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 30, 'ROLE_ADMIN', FALSE),
('user1@example.com', 'Juan', 'Perez', 'Calle Falsa 2', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 25, 'ROLE_USER', FALSE),
('user2@example.com', 'Maria', 'Gomez', 'Calle Falsa 3', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'F', 28, 'ROLE_USER', FALSE),
('user3@example.com', 'Luis', 'Martinez', 'Calle Falsa 4', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 32, 'ROLE_USER', FALSE),
('user4@example.com', 'Ana', 'Lopez', 'Calle Falsa 5', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'F', 27, 'ROLE_USER', FALSE),
('user5@example.com', 'Carlos', 'Diaz', 'Calle Falsa 6', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 29, 'ROLE_USER', FALSE),
('user6@example.com', 'Sofia', 'Fernandez', 'Calle Falsa 7', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'F', 26, 'ROLE_USER', FALSE),
('user7@example.com', 'Diego', 'Rojas', 'Calle Falsa 8', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 31, 'ROLE_USER', FALSE),
('user8@example.com', 'Laura', 'Vargas', 'Calle Falsa 9', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'F', 24, 'ROLE_USER', FALSE),
('user9@example.com', 'Martin', 'Sanchez', 'Calle Falsa 10', '$2a$10$7QkP2.fT5XHfFJpR6JKzKebpUPU4ZV0txQ0oRrjDhO8kvlq3V0bG6', 'M', 33, 'ROLE_USER', FALSE);

-- =========================
-- Tabla ingredient
-- =========================
CREATE TABLE IF NOT EXISTS ingredient (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    stock INT NOT NULL
);

-- Ingredientes generales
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
(10, 'Jamon', 20),
-- Ingredientes autocontenidos para productos simples
(11, 'Alfajor', 50),
(12, 'Galletitas', 40),
(13, 'Papas Fritas', 30);

-- =========================
-- Tabla product
-- =========================
CREATE TABLE IF NOT EXISTS product (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    description VARCHAR(255) NOT NULL,
    category VARCHAR(255) NOT NULL,
    price NUMERIC(10,2) NOT NULL,
    stock INT NOT NULL
);

INSERT INTO product (id, name, description, category, price, stock) VALUES
(1, 'Hamburguesa Clasica', 'Carne, queso y verduras', 'Comida', 350.0, 15),
(2, 'Hamburguesa Doble', 'Doble carne y queso', 'Comida', 450.0, 10),
(3, 'Veggie Burger', 'Solo vegetales frescos', 'Comida', 300.0, 12),
(4, 'Hot Dog', 'Pan con salchicha y salsas', 'Comida', 200.0, 20),
(5, 'Sandwich de Jamon', 'Jamon y queso', 'Comida', 180.0, 25),
(6, 'Alfajor', 'Dulce de leche y chocolate', 'Kiosco',100.0, 50),
(7, 'Galletitas', 'Varios sabores', 'Kiosco',80.0, 40),
(8, 'Papas Fritas', 'Porcion mediana','Comida', 120.0, 30),
(9, 'Ensalada Mixta', 'Lechuga, tomate, pepino', 'Comida',250.0, 15),
(10, 'Hamburguesa Especial', 'Carne, queso, lechuga, tomate','Comida', 400.0, 8);

-- =========================
-- Tabla product_ingredient
-- =========================
CREATE TABLE IF NOT EXISTS product_ingredient (
    product_id INT NOT NULL,
    ingredient_id INT NOT NULL,
    quantity INT NOT NULL,
    PRIMARY KEY (product_id, ingredient_id),
    FOREIGN KEY (product_id) REFERENCES product(id),
    FOREIGN KEY (ingredient_id) REFERENCES ingredient(id)
);

-- Relación producto ↔ ingrediente (incluyendo autocontenidos)
-- Hamburguesas
INSERT INTO product_ingredient (product_id, ingredient_id, quantity) VALUES
(1, 1, 1),
(1, 2, 1),
(1, 3, 1),
(1, 4, 1),
(1, 5, 1),
(1, 6, 1),

(2, 4, 1),
(2, 5, 2),
(2, 6, 1),

(3, 1, 1),
(3, 2, 1),
(3, 3, 1),
(3, 6, 1),

(4, 6, 1),
(4, 5, 1),
(4, 7, 1),
(4, 8, 1),

(5, 4, 1),
(5, 10,1),
(5, 6, 2),

(9, 1, 1),
(9, 2, 1),
(9, 9, 1),

(10,1, 1),
(10,2, 1),
(10,4, 1),
(10,5, 1),
(10,6, 1);

-- Productos simples autocontenidos
INSERT INTO product_ingredient (product_id, ingredient_id, quantity) VALUES
(6, 11, 1),  -- Alfajor
(7, 12, 1),  -- Galletitas
(8, 13, 1);  -- Papas Fritas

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

CREATE TABLE IF NOT EXISTS combo_product (
    combo_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,  -- cantidad del producto en el combo
    PRIMARY KEY (combo_id, product_id),
    FOREIGN KEY (combo_id) REFERENCES combo(id),
    FOREIGN KEY (product_id) REFERENCES product(id)
);

-- Inserciones de combos
INSERT INTO combo (id, name, description, price, available) VALUES
(1, 'Combo Hamburguesa + Papas + Gaseosa', 'Hamburguesa clásica con papas fritas y gaseosa', 800.00, TRUE),
(2, 'Combo Doble Burger + Papas', 'Hamburguesa doble con papas fritas', 950.00, TRUE),
(3, 'Combo Veggie + Ensalada', 'Hamburguesa vegetariana con ensalada fresca', 700.00, TRUE),
(4, 'Combo Hot Dog + Papas + Gaseosa', 'Hot dog con papas fritas y gaseosa', 750.00, TRUE),
(5, 'Combo Milanesa + Puré + Agua', 'Milanesa con puré y agua mineral', 850.00, TRUE);

-- Relaciones combo ↔ producto con quantity
-- Combo 1: Hamburguesa + Papas + Gaseosa (1 unidad de cada)
INSERT INTO combo_product (combo_id, product_id, quantity) VALUES
(1, 1, 1),  -- Hamburguesa Clasica
(1, 8, 1),  -- Papas Fritas
(1, 7, 1);  -- Galletitas (postre simbólico)

-- Combo 2: Doble Burger + Papas
INSERT INTO combo_product (combo_id, product_id, quantity) VALUES
(2, 2, 1),  -- Hamburguesa Doble
(2, 8, 1);  -- Papas Fritas

-- Combo 3: Veggie + Ensalada
INSERT INTO combo_product (combo_id, product_id, quantity) VALUES
(3, 3, 1),  -- Veggie Burger
(3, 9, 1);  -- Ensalada Mixta

-- Combo 4: Hot Dog + Papas
INSERT INTO combo_product (combo_id, product_id, quantity) VALUES
(4, 4, 1),  -- Hot Dog
(4, 8, 1);  -- Papas Fritas

-- Combo 5: Milanesa + Puré
INSERT INTO combo_product (combo_id, product_id, quantity) VALUES
(5, 5, 1),  -- Sandwich de Jamon (simula milanesa)
(5, 9, 1);  -- Ensalada Mixta (simula puré)

-- =========================
-- Tabla promotion
-- =========================
CREATE TABLE IF NOT EXISTS promotion (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) UNIQUE NOT NULL,
    description TEXT NOT NULL,
    price NUMERIC(10,2) NOT NULL,
    available BOOLEAN NOT NULL
);

-- =========================
-- Tabla promotion_product
-- =========================
CREATE TABLE IF NOT EXISTS promotion_product (
    promotion_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    PRIMARY KEY (promotion_id, product_id),
    FOREIGN KEY (promotion_id) REFERENCES promotion(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES product(id)
);

-- =========================
-- Tabla promotion_combo
-- =========================
CREATE TABLE IF NOT EXISTS promotion_combo (
    promotion_id INT NOT NULL,
    combo_id INT NOT NULL,
    quantity INT NOT NULL,
    PRIMARY KEY (promotion_id, combo_id),
    FOREIGN KEY (promotion_id) REFERENCES promotion(id) ON DELETE CASCADE,
    FOREIGN KEY (combo_id) REFERENCES combo(id)
);

-- =========================
-- Inserción de promociones
-- =========================

INSERT INTO promotion (id, name, description, price, available) VALUES
(1, 'Promo Verano', 'Hamburguesa clásica + papas + gaseosa', 750.00, TRUE),
(2, 'Promo Doble Sabor', 'Combo Doble Burger + Alfajor', 999.00, TRUE),
(3, 'Promo Veggie Fit', 'Veggie Burger + Ensalada + Agua', 850.00, TRUE),
(4, 'Promo Kiosco', 'Galletitas + Alfajor', 160.00, TRUE),
(5, 'Promo Familiar', '2 Combos + Papas extra', 1600.00, TRUE);

-- =========================
-- Relaciones promoción ↔ producto
-- =========================

-- Promo Verano: Hamburguesa + Papas + Gaseosa
INSERT INTO promotion_product (promotion_id, product_id, quantity) VALUES
(1, 1, 1),  -- Hamburguesa clásica
(1, 8, 1),  -- Papas fritas
(1, 7, 1);  -- Galletitas (postre simbólico)

-- Promo Doble Sabor: Combo doble burger + Alfajor
INSERT INTO promotion_combo (promotion_id, combo_id, quantity) VALUES
(2, 2, 1);  -- Combo Doble Burger + Papas
INSERT INTO promotion_product (promotion_id, product_id, quantity) VALUES
(2, 6, 1);  -- Alfajor

-- Promo Veggie Fit: Veggie + Ensalada + Agua
INSERT INTO promotion_product (promotion_id, product_id, quantity) VALUES
(3, 3, 1),  -- Veggie Burger
(3, 9, 1),  -- Ensalada Mixta
(3, 7, 1);  -- Galletitas como bebida simbólica

-- Promo Kiosco: solo productos del kiosco
INSERT INTO promotion_product (promotion_id, product_id, quantity) VALUES
(4, 6, 1),  -- Alfajor
(4, 7, 1);  -- Galletitas

-- Promo Familiar: 2 combos + papas extra
INSERT INTO promotion_combo (promotion_id, combo_id, quantity) VALUES
(5, 1, 1),  -- Combo Hamburguesa + Papas + Gaseosa
(5, 4, 1);  -- Combo Hot Dog + Papas + Gaseosa
INSERT INTO promotion_product (promotion_id, product_id, quantity) VALUES
(5, 8, 2);  -- Papas fritas extra

-- =========================
-- Tabla orders
-- =========================
CREATE TABLE IF NOT EXISTS orders (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    hour TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
    );

-- =========================
-- Tabla order_combos
-- =========================
CREATE TABLE IF NOT EXISTS order_combos (
    order_id INT NOT NULL,
    combo_id INT NOT NULL,
    PRIMARY KEY (order_id, combo_id),
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (combo_id) REFERENCES combo(id)
    );

-- =========================
-- Tabla order_offers
-- =========================
CREATE TABLE IF NOT EXISTS order_offers (
    order_id INT NOT NULL,
    offer_id INT NOT NULL,
    PRIMARY KEY (order_id, offer_id),
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (offer_id) REFERENCES promotion(id)  -- 👈 si Offer = Promotion
    );
