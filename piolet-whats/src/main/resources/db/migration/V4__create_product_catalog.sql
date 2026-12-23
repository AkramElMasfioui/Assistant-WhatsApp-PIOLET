CREATE TABLE products (
    code VARCHAR(20) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    unit_area NUMERIC(10, 2) NOT NULL CHECK (unit_area > 0),
    unit_price NUMERIC(10, 2) NOT NULL CHECK (unit_price > 0),
    stock INTEGER NOT NULL CHECK (stock >= 0)
);

INSERT INTO products (code, name, unit_area, unit_price, stock)
VALUES
    ('STD', 'Standard', 3.00, 9.20, 40),
    ('HYD', 'Hydrofuge grand format', 3.00, 14.80, 12),
    ('MINI', 'Hydrofuge compacte', 1.50, 8.90, 20);
