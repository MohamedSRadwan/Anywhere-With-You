-- Stored direction of a road's segments is always the allowed travel direction when oneway is true.
-- (The importer reverses OSM ways tagged oneway=-1 so this holds.)
ALTER TABLE roads
    ADD COLUMN oneway boolean NOT NULL DEFAULT false;
