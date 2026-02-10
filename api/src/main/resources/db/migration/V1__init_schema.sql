-- V1: Initial schema for moasallim

CREATE TABLE members (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    nickname        VARCHAR(100) NOT NULL,
    profile_image   VARCHAR(500),
    provider        VARCHAR(20) NOT NULL,
    provider_id     VARCHAR(255) NOT NULL,
    role            VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE budget_books (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    description     VARCHAR(500),
    owner_id        BIGINT NOT NULL REFERENCES members(id),
    invite_code     VARCHAR(20) NOT NULL UNIQUE,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE budget_book_members (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    member_id       BIGINT NOT NULL REFERENCES members(id),
    role            VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    nickname        VARCHAR(50),
    joined_at       TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (budget_book_id, member_id)
);

CREATE TABLE monthly_budgets (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    year            INT NOT NULL,
    month           INT NOT NULL,
    amount          BIGINT NOT NULL,
    UNIQUE (budget_book_id, year, month)
);

CREATE TABLE categories (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    name            VARCHAR(50) NOT NULL,
    type            VARCHAR(10) NOT NULL,
    icon            VARCHAR(50),
    color           VARCHAR(7),
    sort_order      INT NOT NULL DEFAULT 0,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (budget_book_id, name, type)
);

CREATE TABLE transactions (
    id                  BIGSERIAL PRIMARY KEY,
    budget_book_id      BIGINT NOT NULL REFERENCES budget_books(id),
    category_id         BIGINT NOT NULL REFERENCES categories(id),
    member_id           BIGINT NOT NULL REFERENCES budget_book_members(id),
    type                VARCHAR(10) NOT NULL,
    amount              BIGINT NOT NULL,
    description         VARCHAR(255),
    transaction_date    DATE NOT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_transactions_book_date ON transactions(budget_book_id, transaction_date);
