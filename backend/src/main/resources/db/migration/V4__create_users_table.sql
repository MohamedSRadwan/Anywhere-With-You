CREATE TABLE users (
    id                       UUID PRIMARY KEY,
    email                    VARCHAR(255) NOT NULL UNIQUE,
    name                     VARCHAR(100) NOT NULL,
    password_hash            VARCHAR(255),
    authentication_provider  VARCHAR(16) NOT NULL DEFAULT 'LOCAL',
    role                     VARCHAR(16) NOT NULL DEFAULT 'USER',
    status                   VARCHAR(16) NOT NULL DEFAULT 'ACTIVATED',
    created_at               TIMESTAMPTZ NOT NULL,
    updated_at               TIMESTAMPTZ NOT NULL,
    CONSTRAINT users_authentication_provider_check
        CHECK (authentication_provider IN ('LOCAL', 'GOOGLE')),
    CONSTRAINT users_role_check
        CHECK (role IN ('USER', 'MODERATOR', 'ADMIN')),
    CONSTRAINT users_status_check
        CHECK (status IN ('ACTIVATED', 'DEACTIVATED'))
);
