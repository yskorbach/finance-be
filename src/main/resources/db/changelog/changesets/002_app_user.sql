-- Users and roles for JWT auth
CREATE TABLE IF NOT EXISTS app_user (
                                        id          BIGSERIAL PRIMARY KEY,
                                        email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,  -- BCrypt hash
    role        VARCHAR(32)  NOT NULL,  -- USER, ADMIN
    enabled     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- Seed admin (change hash later). Hash == "admin123"
INSERT INTO app_user(email, password, role)
VALUES ('admin@example.com',
        '$2a$12$gN4lV8h1f3qU8vF3A86Jreki8BBk.1N0iY9fJH7VwZr1cKZr0y6jS',
        'ADMIN')
    ON CONFLICT (email) DO NOTHING;
