
CREATE TABLE orders (
                        id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                        user_id BIGINT NOT NULL,
                        total_amount NUMERIC(12, 2) NOT NULL,
                        status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                        CONSTRAINT fk_order_user
                            FOREIGN KEY (user_id)
                                REFERENCES users(id),

                        CONSTRAINT chk_order_total_amount
                            CHECK (total_amount >= 0)
);

CREATE INDEX idx_orders_user_id
    ON orders(user_id);

CREATE TABLE order_items (
                             id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             order_id UUID NOT NULL,
                             product_id UUID NOT NULL,
                             product_name VARCHAR(150) NOT NULL,
                             unit_price NUMERIC(12, 2) NOT NULL,
                             quantity INTEGER NOT NULL,
                             subtotal NUMERIC(12, 2) NOT NULL,

                             CONSTRAINT fk_order_item_order
                                 FOREIGN KEY (order_id)
                                     REFERENCES orders(id)
                                     ON DELETE CASCADE,

                             CONSTRAINT chk_order_item_quantity
                                 CHECK (quantity >= 1),

                             CONSTRAINT chk_order_item_price
                                 CHECK (unit_price >= 0),

                             CONSTRAINT chk_order_item_subtotal
                                 CHECK (subtotal >= 0)
);

CREATE INDEX idx_order_items_order_id
    ON order_items(order_id);

CREATE INDEX idx_order_items_product_id
    ON order_items(product_id);
