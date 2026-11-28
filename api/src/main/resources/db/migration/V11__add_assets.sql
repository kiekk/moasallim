CREATE TABLE asset_accounts (
    id               BIGSERIAL PRIMARY KEY,
    budget_book_id   BIGINT NOT NULL REFERENCES budget_books(id),
    name             VARCHAR(50) NOT NULL,
    type             VARCHAR(20) NOT NULL,
    owner_member_id  BIGINT REFERENCES budget_book_members(id),
    sort_order       INT NOT NULL DEFAULT 0,
    is_active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE asset_balances (
    id                BIGSERIAL PRIMARY KEY,
    asset_account_id  BIGINT NOT NULL REFERENCES asset_accounts(id),
    year              INT NOT NULL,
    month             INT NOT NULL,
    amount            BIGINT NOT NULL,
    updated_at        TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (asset_account_id, year, month)
);
