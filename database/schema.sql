-- Telegram Shop — PostgreSQL schema (reference).
-- The running app uses Hibernate ddl-auto=update to create/evolve these tables,
-- so this file is documentation + a portable starting point for migrations.

CREATE TABLE categories (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(120) NOT NULL,
    icon        VARCHAR(16),
    sort_order  INTEGER      NOT NULL DEFAULT 0,
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    is_deleted  INTEGER      NOT NULL DEFAULT 0,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP
);

CREATE TABLE products (
    id           BIGSERIAL PRIMARY KEY,
    category_id  BIGINT       NOT NULL REFERENCES categories(id),
    name         VARCHAR(200) NOT NULL,
    description  TEXT,
    image_url    TEXT,           -- optional external image URL
    image        TEXT,           -- uploaded image as a base64 data URL (stored in-DB)
    telegram_file_id VARCHAR(200), -- cached Telegram file_id for fast re-sends
    price        NUMERIC(18,2) NOT NULL DEFAULT 0,
    stock_qty    INTEGER       NOT NULL DEFAULT 0,
    is_active    BOOLEAN       NOT NULL DEFAULT TRUE,
    is_deleted   INTEGER       NOT NULL DEFAULT 0,
    created_at   TIMESTAMP     NOT NULL,
    updated_at   TIMESTAMP
);
CREATE INDEX idx_products_category ON products(category_id);

CREATE TABLE customers (
    id          BIGSERIAL PRIMARY KEY,
    telegram_id BIGINT       NOT NULL,
    first_name  VARCHAR(120),
    last_name   VARCHAR(120),
    username    VARCHAR(120),
    phone       VARCHAR(40),
    is_deleted  INTEGER      NOT NULL DEFAULT 0,
    created_at  TIMESTAMP    NOT NULL,
    updated_at  TIMESTAMP,
    CONSTRAINT uk_customers_telegram_id UNIQUE (telegram_id)
);

CREATE TABLE cart_items (
    id          BIGSERIAL PRIMARY KEY,
    customer_id BIGINT  NOT NULL REFERENCES customers(id),
    product_id  BIGINT  NOT NULL REFERENCES products(id),
    quantity    INTEGER NOT NULL DEFAULT 1,
    is_deleted  INTEGER NOT NULL DEFAULT 0,
    created_at  TIMESTAMP NOT NULL,
    updated_at  TIMESTAMP,
    CONSTRAINT uk_cart_customer_product UNIQUE (customer_id, product_id)
);

CREATE TABLE orders (
    id               BIGSERIAL PRIMARY KEY,
    customer_id      BIGINT        NOT NULL REFERENCES customers(id),
    status           VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    total_amount     NUMERIC(18,2) NOT NULL DEFAULT 0,
    delivery_address TEXT,
    phone            VARCHAR(40),
    note             TEXT,
    is_deleted       INTEGER       NOT NULL DEFAULT 0,
    created_at       TIMESTAMP     NOT NULL,
    updated_at       TIMESTAMP
);

CREATE TABLE order_items (
    id           BIGSERIAL PRIMARY KEY,
    order_id     BIGINT        NOT NULL REFERENCES orders(id),
    product_id   BIGINT        REFERENCES products(id),
    product_name VARCHAR(200)  NOT NULL,   -- snapshot at purchase time
    unit_price   NUMERIC(18,2) NOT NULL,
    quantity     INTEGER       NOT NULL,
    line_total   NUMERIC(18,2) NOT NULL
);
CREATE INDEX idx_order_items_order ON order_items(order_id);

-- Per-chat conversation state for the checkout FSM (Telegram updates are stateless).
CREATE TABLE bot_sessions (
    id          BIGSERIAL PRIMARY KEY,
    chat_id     BIGINT      NOT NULL,
    state       VARCHAR(30) NOT NULL DEFAULT 'IDLE',
    tmp_address TEXT,
    tmp_phone   VARCHAR(40),
    is_deleted  INTEGER     NOT NULL DEFAULT 0,
    created_at  TIMESTAMP   NOT NULL,
    updated_at  TIMESTAMP,
    CONSTRAINT uk_bot_sessions_chat_id UNIQUE (chat_id)
);

-- Idempotency ledger: each Telegram update_id is recorded so a redelivered
-- update (common with webhooks) is processed at most once.
CREATE TABLE processed_updates (
    update_id    BIGINT PRIMARY KEY,
    processed_at TIMESTAMP NOT NULL
);
