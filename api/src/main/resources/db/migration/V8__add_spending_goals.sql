CREATE TABLE spending_goals (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    category_id     BIGINT REFERENCES categories(id),
    year            INT NOT NULL,
    month           INT NOT NULL,
    target_amount   BIGINT NOT NULL,
    name            VARCHAR(100) NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (budget_book_id, year, month, category_id)
);
