-- Структура базы. Flyway выполняет этот файл один раз, на пустой базе.

-- Покупатели
CREATE TABLE customers (
    id         SERIAL PRIMARY KEY,
    full_name  VARCHAR(100) NOT NULL,
    email      VARCHAR(100) NOT NULL UNIQUE,
    phone      VARCHAR(20),
    city       VARCHAR(50)  NOT NULL
);

-- Категории товаров
CREATE TABLE categories (
    id    SERIAL PRIMARY KEY,
    name  VARCHAR(50) NOT NULL UNIQUE
);

-- Товары (1 категория : N товаров)
CREATE TABLE products (
    id           SERIAL PRIMARY KEY,
    name         VARCHAR(100)   NOT NULL,
    price        NUMERIC(10, 2) NOT NULL CHECK (price > 0),
    stock        INT            NOT NULL DEFAULT 0 CHECK (stock >= 0),
    category_id  INT            NOT NULL REFERENCES categories (id)
);

-- Заказы (1 покупатель : N заказов)
CREATE TABLE orders (
    id           SERIAL PRIMARY KEY,
    customer_id  INT         NOT NULL REFERENCES customers (id),
    created_at   TIMESTAMP   NOT NULL DEFAULT now(),
    status       VARCHAR(20) NOT NULL DEFAULT 'NEW'
                 CHECK (status IN ('NEW', 'PAID', 'SHIPPED', 'CANCELLED'))
);

-- Позиции заказа: промежуточная таблица для связи M:N (заказы <-> товары)
-- price — цена на момент покупки: цена товара может измениться позже,
-- а сумма старого заказа меняться не должна. Поэтому это не дублирование.
CREATE TABLE order_items (
    order_id    INT            NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id  INT            NOT NULL REFERENCES products (id),
    quantity    INT            NOT NULL CHECK (quantity > 0),
    price       NUMERIC(10, 2) NOT NULL CHECK (price > 0),
    PRIMARY KEY (order_id, product_id)
);

-- Индексы на внешние ключи: по ним делаются JOIN
CREATE INDEX idx_products_category ON products (category_id);
CREATE INDEX idx_orders_customer  ON orders (customer_id);

-- VIEW: сумма каждого заказа
CREATE VIEW order_totals AS
SELECT o.id AS order_id, o.customer_id, o.status,
       SUM(oi.quantity * oi.price) AS total
FROM orders o
JOIN order_items oi ON oi.order_id = o.id
GROUP BY o.id, o.customer_id, o.status;
