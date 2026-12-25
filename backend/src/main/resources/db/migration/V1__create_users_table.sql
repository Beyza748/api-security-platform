CREATE TABLE users(
    id BIGSERIAL PRIMARY KEY ,
    email VARCHAR(255) NOT NULL UNIQUE ,
    password_hash VARCHAR(255) NOT NULL ,
    full_name VARCHAR(120) NOT NULL ,
    role VARCHAR(30) NOT NULL ,
    active BOOLEAN NOT NULL DEFAULT TRUE ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW() ,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users(email);