CREATE TABLE reviews (
                         id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                         user_id BIGINT NOT NULL,
                         product_id UUID NOT NULL,
                         rating INTEGER NOT NULL,
                         comment TEXT,
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT fk_review_user
                             FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,

                         CONSTRAINT fk_review_product
                             FOREIGN KEY (product_id) REFERENCES products(id),

                         CONSTRAINT chk_review_rating
                             CHECK (rating BETWEEN 1 AND 5),

                         CONSTRAINT uk_review_user_product
                             UNIQUE (user_id, product_id)
);

CREATE INDEX idx_reviews_product_id ON reviews(product_id);
CREATE INDEX idx_reviews_user_id ON reviews(user_id);