CREATE TABLE unit_prices (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    type            VARCHAR(30) NOT NULL,
    price_per_unit  NUMERIC(10,2) NOT NULL,
    unit            VARCHAR(20) NOT NULL DEFAULT 'kg',
    notes           VARCHAR(255),
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (budget_book_id, type)
);
