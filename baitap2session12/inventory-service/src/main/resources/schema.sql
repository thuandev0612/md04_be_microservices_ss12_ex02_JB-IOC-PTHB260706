CREATE TABLE IF NOT EXISTS products (
    product_id BIGINT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    stock INTEGER NOT NULL CHECK (stock >= 0)
);

INSERT INTO products (product_id, name, stock) VALUES
    (1, 'Chuột không dây', 100),
    (2, 'Bàn phím cơ', 50)
ON CONFLICT (product_id) DO NOTHING;

CREATE TABLE IF NOT EXISTS processed_orders (
    order_id UUID PRIMARY KEY
);
