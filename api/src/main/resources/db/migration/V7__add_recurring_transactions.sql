CREATE TABLE recurring_transactions (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    category_id     BIGINT NOT NULL REFERENCES categories(id),
    member_id       BIGINT NOT NULL REFERENCES budget_book_members(id),
    type            VARCHAR(10) NOT NULL,
    amount          BIGINT NOT NULL,
    description     VARCHAR(255),
    payment_type    VARCHAR(20),
    payment_detail  VARCHAR(50),
    account_number  VARCHAR(50),
    day_of_month    INT NOT NULL DEFAULT 1,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);
