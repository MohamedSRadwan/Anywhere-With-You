CREATE TABLE favorite_places (
    id       UUID PRIMARY KEY,
    user_id  UUID NOT NULL REFERENCES users(id),
    name     VARCHAR(255) NOT NULL,
    location geometry(Point, 4326) NOT NULL,
    type     VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT favorite_places_type_check
        CHECK (type IN ('HOME', 'WORK', 'OTHER'))
);

CREATE INDEX favorite_places_user_id_idx ON favorite_places (user_id);
CREATE INDEX favorite_places_location_idx ON favorite_places USING GIST (location);
