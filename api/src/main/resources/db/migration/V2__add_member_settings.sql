-- V2: Member settings for Gemini API key storage

CREATE TABLE member_settings (
    id              BIGSERIAL PRIMARY KEY,
    member_id       BIGINT NOT NULL UNIQUE REFERENCES members(id),
    gemini_api_key  VARCHAR(500),
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);
