CREATE TABLE roads (
    id          BIGSERIAL PRIMARY KEY,
    name        TEXT,
    geom        geometry(LineString, 4326) NOT NULL
);

CREATE INDEX roads_geom_idx ON roads USING GIST (geom);
