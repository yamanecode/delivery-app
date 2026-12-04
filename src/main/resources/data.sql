-- ============================================================
--  CLIENTS
-- ============================================================
INSERT INTO client (name, email, phone, address, active) VALUES
('Ana Souza',        'ana.souza@email.com',        '(11) 91234-5678', 'Rua das Flores, 120 - São Paulo/SP',    TRUE),
('Bruno Lima',       'bruno.lima@email.com',       '(11) 92345-6789', 'Av. Paulista, 1500 - São Paulo/SP',     TRUE),
('Carla Mendes',     'carla.mendes@email.com',     '(21) 93456-7890', 'Rua da Praia, 45 - Rio de Janeiro/RJ',  TRUE),
('Diego Ferreira',   'diego.ferreira@email.com',   '(31) 94567-8901', 'Rua Minas, 300 - Belo Horizonte/MG',    TRUE),
('Elisa Rocha',      'elisa.rocha@email.com',      '(41) 95678-9012', 'Av. Batel, 900 - Curitiba/PR',          FALSE),
('Felipe Almeida',   'felipe.almeida@email.com',   '(51) 96789-0123', 'Rua dos Andradas, 250 - Porto Alegre/RS', TRUE);

-- ============================================================
--  RESTAURANTS
-- ============================================================
INSERT INTO restaurant (name, category, address, phone, delivery_fee, active, rating) VALUES
('Sabor Mineiro',   'Brazilian',    'Rua das Acácias, 10 - São Paulo/SP',   '(11) 3000-1111', 6.50,  TRUE,  4.7),
('Pizza Nona',      'Italian',      'Av. Itália, 200 - São Paulo/SP',        '(11) 3000-2222', 8.00,  TRUE,  4.5),
('Sushi Zen',       'Japanese',     'Rua do Japão, 55 - São Paulo/SP',       '(11) 3000-3333', 12.00, TRUE,  4.8),
('Burger House',    'Burgers',      'Av. Brasil, 1234 - Rio de Janeiro/RJ',  '(21) 3000-4444', 5.00,  TRUE,  4.3),
('Taco Loco',       'Mexican',      'Rua do México, 88 - Rio de Janeiro/RJ', '(21) 3000-5555', 7.50,  FALSE, 4.0),
('Café da Esquina', 'Coffee Shop',  'Rua Central, 12 - Curitiba/PR',         '(41) 3000-6666', 0.00,  TRUE,  4.6);

-- ============================================================
--  PRODUCTS
--  restaurant_id -> insertion order above (1 to 6)
-- ============================================================
INSERT INTO product (name, description, price, category, available, restaurant_id) VALUES
-- Sabor Mineiro (id 1)
('Chicken with Okra',  'Free-range chicken with okra and angu',   32.90, 'Main Course',     TRUE,  1),
('Feijão Tropeiro',    'Tropeiro beans with pork cracklings',     28.50, 'Main Course',     TRUE,  1),
('Cheese Bread (6)',   'Portion of Minas-style cheese bread',     15.00, 'Appetizer',       TRUE,  1),
-- Pizza Nona (id 2)
('Pizza Margherita',   'Tomato sauce, mozzarella, tomato and basil', 45.00, 'Pizza',        TRUE,  2),
('Pizza Calabresa',    'Sliced calabresa sausage, onion and mozzarella', 48.00, 'Pizza',    TRUE,  2),
('Four Cheese Pizza',  'Mozzarella, provolone, gorgonzola and parmesan', 52.00, 'Pizza',    TRUE,  2),
-- Sushi Zen (id 3)
('Sushi Combo 20 pcs', 'Assorted sashimi, nigiri and uramaki',    89.90, 'Combo',           TRUE,  3),
('Salmon Temaki',      'Seaweed cone with salmon and cream cheese', 24.50, 'Temaki',        TRUE,  3),
('Hot Roll (8)',       'Breaded salmon hot roll',                 29.90, 'Appetizer',       TRUE,  3),
-- Burger House (id 4)
('X-Burger',           'Bun, beef patty, cheese and special sauce', 22.00, 'Burger',        TRUE,  4),
('X-Bacon',            'Bun, beef patty, cheese, bacon and onion', 28.00, 'Burger',         TRUE,  4),
('Medium Fries',       'Portion of crispy french fries',          14.50, 'Side',            TRUE,  4),
-- Taco Loco (id 5)
('Beef Taco',          'Tortilla with beef, cheese and pico de gallo', 18.00, 'Taco',       TRUE,  5),
('Nachos',             'Nachos with cheddar cheese and guacamole', 21.00, 'Appetizer',      TRUE,  5),
-- Café da Esquina (id 6)
('Cappuccino',         'Traditional cappuccino 200ml',            9.50, 'Drink',            TRUE,  6),
('Croissant',          'Butter croissant',                         8.00, 'Bakery',           TRUE,  6),
('Carrot Cake',        'Slice of carrot cake with chocolate',      7.50, 'Bakery',           FALSE, 6);

-- ============================================================
--  ORDERS
--  order_status values must match the enum names.
--  Adjust them if your OrderStatus has other values.
-- ============================================================
INSERT INTO orders (order_number, order_date, delivery, subtotal, delivery_fee, total_value, order_status, client_id, restaurant_id) VALUES
('PED-0001', '2026-10-20 12:15:00', TRUE, 32.90, 6.50, 39.40,  'DELIVERED',   1, 1),
('PED-0002', '2026-10-20 19:40:00', TRUE, 93.00, 8.00, 101.00, 'DELIVERED',   2, 2),
('PED-0003', '2026-10-21 11:05:00', TRUE, 89.90, 12.00, 101.90,'DELIVERED',   3, 3),
('PED-0004', '2026-10-22 20:30:00', FALSE, 36.50, 5.00, 41.50, 'PENDING',   4, 4),
('PED-0005', '2026-10-23 10:10:00', TRUE, 28.50, 6.50, 35.00,  'CONFIRMED', 1, 1),
('PED-0006', '2026-10-23 18:55:00', TRUE, 50.00, 8.00, 58.00,  'PREPARING', 2, 2),
('PED-0007', '2026-10-23 19:15:00', FALSE, 18.00, 7.50, 25.50, 'CANCELLED',  4, 5),
('PED-0008', '2026-10-23 20:05:00', TRUE, 9.50, 0.00, 9.50,    'PENDING',   6, 6);

-- ============================================================
--  ORDER ITEMS
--  total_price = quantity * unit_price
-- ============================================================
INSERT INTO order_item (order_id, product_id, quantity, unit_price, total_price) VALUES
-- PED-0001 (Sabor Mineiro)
(1, 1, 1, 32.90, 32.90),

-- PED-0002 (Pizza Nona)
(2, 4, 1, 45.00, 45.00),
(2, 5, 1, 48.00, 48.00),

-- PED-0003 (Sushi Zen)
(3, 7, 1, 89.90, 89.90),

-- PED-0004 (Burger House)
(4, 10, 1, 22.00, 22.00),
(4, 12, 1, 14.50, 14.50),

-- PED-0005 (Sabor Mineiro)
(5, 2, 1, 28.50, 28.50),

-- PED-0006 (Pizza Nona)
(6, 6, 1, 52.00, 52.00),

-- PED-0007 (Taco Loco)
(7, 13, 1, 18.00, 18.00),

-- PED-0008 (Café da Esquina)
(8, 15, 1, 9.50, 9.50);