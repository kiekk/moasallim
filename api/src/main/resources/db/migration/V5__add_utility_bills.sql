CREATE TABLE utility_bills (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    year            INT NOT NULL,
    month           INT NOT NULL,
    type            VARCHAR(20) NOT NULL,
    amount          BIGINT NOT NULL,
    notes           VARCHAR(500),
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (budget_book_id, year, month, type)
);
