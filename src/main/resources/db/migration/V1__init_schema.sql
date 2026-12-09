-- Nestify Initial Database Schema (PostgreSQL)

CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255),
    email       VARCHAR(255) UNIQUE,
    password    VARCHAR(255),
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP
);

CREATE TABLE IF NOT EXISTS houses (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    address     VARCHAR(255),
    city        VARCHAR(255),
    invite_code VARCHAR(255) NOT NULL UNIQUE,
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP
);

CREATE TABLE IF NOT EXISTS house_members (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users(id),
    house_id    BIGINT       NOT NULL REFERENCES houses(id),
    member_role VARCHAR(255) NOT NULL,
    joined_at   TIMESTAMP,
    CONSTRAINT uk_house_user UNIQUE (house_id, user_id)
);

CREATE TABLE IF NOT EXISTS event_categories (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    color_code  VARCHAR(7)   NOT NULL,
    house_id    BIGINT       NOT NULL REFERENCES houses(id)
);

CREATE TABLE IF NOT EXISTS events (
    id                BIGSERIAL PRIMARY KEY,
    title             VARCHAR(255) NOT NULL,
    description       VARCHAR(255),
    start_date_time   TIMESTAMP    NOT NULL,
    end_date_time     TIMESTAMP,
    all_day           BOOLEAN      NOT NULL DEFAULT FALSE,
    location          VARCHAR(255),
    event_category_id BIGINT       NOT NULL REFERENCES event_categories(id),
    house_id          BIGINT       NOT NULL REFERENCES houses(id),
    assigned_user_id  BIGINT       REFERENCES users(id),
    created_at        TIMESTAMP,
    updated_at        TIMESTAMP
);

CREATE TABLE IF NOT EXISTS house_needs (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    created_by  BIGINT       NOT NULL REFERENCES users(id),
    house_id    BIGINT       NOT NULL REFERENCES houses(id),
    status      VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP
);

CREATE TABLE IF NOT EXISTS transactions (
    id               BIGSERIAL PRIMARY KEY,
    title            VARCHAR(255),
    amount           NUMERIC(12, 2) NOT NULL,
    type             VARCHAR(255)   NOT NULL,
    category         VARCHAR(255)   NOT NULL,
    transaction_date DATE           NOT NULL,
    user_id          BIGINT         NOT NULL REFERENCES users(id),
    house_id         BIGINT         NOT NULL REFERENCES houses(id),
    created_at       TIMESTAMP,
    updated_at       TIMESTAMP
);

-- Foreign key indexes for faster house-scoped queries
CREATE INDEX IF NOT EXISTS idx_house_members_user_id ON house_members(user_id);
CREATE INDEX IF NOT EXISTS idx_event_categories_house_id ON event_categories(house_id);
CREATE INDEX IF NOT EXISTS idx_events_house_id ON events(house_id);
CREATE INDEX IF NOT EXISTS idx_house_needs_house_id ON house_needs(house_id);
CREATE INDEX IF NOT EXISTS idx_transactions_house_id ON transactions(house_id);
