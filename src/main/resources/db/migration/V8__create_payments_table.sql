
CREATE TABLE payments (
                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          order_id UUID NOT NULL,
                          amount NUMERIC(12, 2) NOT NULL,
                          currency VARCHAR(3) NOT NULL DEFAULT 'USD',
                          status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                          payment_method VARCHAR(30) NOT NULL,
                          transaction_reference VARCHAR(255),
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT fk_payment_order
                              FOREIGN KEY (order_id) REFERENCES orders(id),

                          CONSTRAINT chk_payment_amount
                              CHECK (amount >= 0),

                          CONSTRAINT uk_payment_transaction_reference
                              UNIQUE (transaction_reference)
);

CREATE INDEX idx_payments_order_id ON payments(order_id);
CREATE INDEX idx_payments_status ON payments(status);
