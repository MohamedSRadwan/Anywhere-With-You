CREATE TABLE users (
    id                      uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    email                   varchar(255) NOT NULL,
    name                    varchar(100) NOT NULL,
    password_hash           varchar(255),
    authentication_provider varchar(20)  NOT NULL DEFAULT 'LOCAL',
    role                    varchar(20)  NOT NULL DEFAULT 'USER',
    status                  varchar(20)  NOT NULL DEFAULT 'ACTIVE',
    created_at              timestamptz  NOT NULL DEFAULT now(),
    updated_at              timestamptz  NOT NULL DEFAULT now(),
    CONSTRAINT ck_users_provider CHECK (authentication_provider IN ('LOCAL', 'GOOGLE')),
    CONSTRAINT ck_users_role     CHECK (role IN ('USER', 'MODERATOR', 'ADMIN')),
    CONSTRAINT ck_users_status   CHECK (status IN ('ACTIVATED', 'DEACTIVATED')),
    CONSTRAINT ck_users_password CHECK (authentication_provider <> 'LOCAL' OR password_hash IS NOT NULL)
);

CREATE UNIQUE INDEX uq_users_email ON users (lower(email));

CREATE TRIGGER trg_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

CREATE TABLE refresh_tokens (
    id         uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    uuid         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash varchar(255) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    expires_at timestamptz  NOT NULL,
    revoked_at TIMESTAMPTZ,
    CONSTRAINT uq_refresh_tokens_token_hash UNIQUE (token_hash)
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens (expires_at);
