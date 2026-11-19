-- Baseline schema for FRESH PostgreSQL databases.
-- Existing environments should be inspected, backed up and baselined at version 1.
CREATE TABLE tb_user (
    id UUID PRIMARY KEY,
    name VARCHAR(300) NOT NULL,
    email VARCHAR(300) NOT NULL UNIQUE,
    password VARCHAR(300) NOT NULL,
    created_date TIMESTAMP(6) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    role VARCHAR(20) NOT NULL DEFAULT 'USER'
);

CREATE TABLE tb_product (
    id UUID PRIMARY KEY,
    name VARCHAR(300) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    price NUMERIC(10, 2) NOT NULL,
    stock INTEGER NOT NULL,
    image_url VARCHAR(2048),
    CONSTRAINT ck_product_stock_nonnegative CHECK (stock >= 0),
    CONSTRAINT ck_product_price_positive CHECK (price > 0)
);

CREATE TABLE tb_cart (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    created_date TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES tb_user (id)
);

CREATE TABLE tb_cart_item (
    id UUID PRIMARY KEY,
    cart_id UUID NOT NULL,
    product_id UUID NOT NULL,
    quantity INTEGER NOT NULL,
    CONSTRAINT fk_cart_item_cart FOREIGN KEY (cart_id) REFERENCES tb_cart (id),
    CONSTRAINT fk_cart_item_product FOREIGN KEY (product_id) REFERENCES tb_product (id),
    CONSTRAINT uk_cart_item_cart_product UNIQUE (cart_id, product_id),
    CONSTRAINT ck_cart_item_quantity_positive CHECK (quantity > 0)
);

CREATE TABLE tb_orders (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL,
    total NUMERIC(12, 2) NOT NULL,
    created_date TIMESTAMP(6) NOT NULL,
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES tb_user (id)
);

CREATE TABLE tb_order_item (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL,
    product_id UUID NOT NULL,
    product_name VARCHAR(300) NOT NULL,
    unit_price NUMERIC(10, 2) NOT NULL,
    quantity INTEGER NOT NULL,
    subtotal NUMERIC(12, 2) NOT NULL,
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES tb_orders (id),
    CONSTRAINT fk_order_item_product FOREIGN KEY (product_id) REFERENCES tb_product (id),
    CONSTRAINT ck_order_item_quantity_positive CHECK (quantity > 0)
);

CREATE INDEX idx_orders_user_created ON tb_orders (user_id, created_date DESC);
CREATE INDEX idx_order_item_product ON tb_order_item (product_id);
CREATE INDEX idx_cart_item_product ON tb_cart_item (product_id);
CREATE UNIQUE INDEX uk_user_email_lower ON tb_user (lower(email));
