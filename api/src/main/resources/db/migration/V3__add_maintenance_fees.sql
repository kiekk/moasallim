-- V3: Maintenance fee management with file attachments

CREATE TABLE maintenance_fees (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    year            INT NOT NULL,
    month           INT NOT NULL,
    amount          BIGINT NOT NULL,
    paid_date       DATE,
    notes           VARCHAR(500),
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (budget_book_id, year, month)
);

CREATE TABLE maintenance_fee_attachments (
    id                  BIGSERIAL PRIMARY KEY,
    maintenance_fee_id  BIGINT NOT NULL REFERENCES maintenance_fees(id) ON DELETE CASCADE,
    file_name           VARCHAR(255) NOT NULL,
    file_url            VARCHAR(1000) NOT NULL,
    file_size           BIGINT NOT NULL,
    content_type        VARCHAR(100) NOT NULL,
    storage_path        VARCHAR(500) NOT NULL,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);
