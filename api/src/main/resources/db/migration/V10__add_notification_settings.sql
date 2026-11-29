CREATE TABLE notification_settings (
    id              BIGSERIAL PRIMARY KEY,
    member_id       BIGINT NOT NULL REFERENCES members(id),
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    budget_alert_enabled    BOOLEAN NOT NULL DEFAULT TRUE,
    budget_alert_threshold  INT NOT NULL DEFAULT 80,
    maintenance_reminder    BOOLEAN NOT NULL DEFAULT TRUE,
    food_waste_reminder     BOOLEAN NOT NULL DEFAULT FALSE,
    food_waste_reminder_day VARCHAR(20),
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (member_id, budget_book_id)
);
