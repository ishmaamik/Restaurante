
CREATE TABLE orders (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    user_id INTEGER NOT NULL,

    table_number INTEGER,

    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,

    status VARCHAR(30) NOT NULL DEFAULT 'PLACED',

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT chk_order_total_amount
        CHECK (total_amount >= 0),

    CONSTRAINT chk_order_status
        CHECK (status IN ('PLACED', 'CONFIRMED', 'PREPARING', 'READY', 'SERVED')),

    CONSTRAINT chk_order_table_number
        CHECK (table_number IS NULL OR table_number > 0)
);


CREATE TABLE order_items (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    order_id INTEGER NOT NULL,

    menu_item_id INTEGER NOT NULL,

    item_name VARCHAR(255) NOT NULL,

    unit_price DECIMAL(10, 2) NOT NULL,

    quantity INTEGER NOT NULL,

    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id)
        REFERENCES orders(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_order_items_menu_item
        FOREIGN KEY (menu_item_id)
        REFERENCES menu_items(id),

    CONSTRAINT chk_order_item_price
        CHECK (unit_price >= 0),

    CONSTRAINT chk_order_item_quantity
        CHECK (quantity > 0)
);


CREATE INDEX idx_orders_user_id
    ON orders(user_id);

CREATE INDEX idx_orders_status
    ON orders(status);

CREATE INDEX idx_order_items_order_id
    ON order_items(order_id);

CREATE INDEX idx_order_items_menu_item_id
    ON order_items(menu_item_id);