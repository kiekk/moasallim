-- V4: Food waste discharge tracking

CREATE TABLE food_waste_records (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    record_date     DATE NOT NULL,
    weight          NUMERIC(6,2) NOT NULL,
    notes           VARCHAR(500),
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_food_waste_book_date ON food_waste_records(budget_book_id, record_date);
