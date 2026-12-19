ALTER TABLE roads
    ADD COLUMN IF NOT EXISTS walk_access boolean NOT NULL DEFAULT true,
    ADD COLUMN IF NOT EXISTS ride_access boolean NOT NULL DEFAULT true;

ALTER TABLE roads DROP CONSTRAINT ck_roads_type;

UPDATE roads SET type = 'OTHER'
WHERE type NOT IN (
                   'MOTORWAY', 'TRUNK', 'PRIMARY', 'SECONDARY', 'TERTIARY', 'UNCLASSIFIED', 'RESIDENTIAL',
                   'LIVING_STREET', 'SERVICE', 'PEDESTRIAN', 'FOOTWAY', 'PATH', 'STEPS', 'CROSSING',
                   'FOOTBRIDGE', 'OTHER');

ALTER TABLE roads
    ADD CONSTRAINT ck_roads_type CHECK (type IN (
                                                 'MOTORWAY', 'TRUNK', 'PRIMARY', 'SECONDARY', 'TERTIARY', 'UNCLASSIFIED', 'RESIDENTIAL',
                                                 'LIVING_STREET', 'SERVICE', 'PEDESTRIAN', 'FOOTWAY', 'PATH', 'STEPS', 'CROSSING',
                                                 'FOOTBRIDGE', 'OTHER'));

UPDATE roads SET ride_access = false
WHERE type IN ('PEDESTRIAN', 'FOOTWAY', 'PATH', 'STEPS', 'CROSSING', 'FOOTBRIDGE');

UPDATE roads SET walk_access = false WHERE type = 'MOTORWAY';

ALTER TABLE roads
    ADD CONSTRAINT ck_roads_some_access CHECK (walk_access OR ride_access);

ALTER TABLE road_segments
    ADD COLUMN IF NOT EXISTS from_osm_node bigint,
    ADD COLUMN IF NOT EXISTS to_osm_node bigint,
    ADD COLUMN IF NOT EXISTS piece_idx smallint NOT NULL DEFAULT 0;

CREATE UNIQUE INDEX IF NOT EXISTS uq_road_segments_osm_identity
    ON road_segments (road_id, from_osm_node, to_osm_node, piece_idx);

CREATE TABLE IF NOT EXISTS road_access_overrides (
                                                     osm_id      bigint PRIMARY KEY,
                                                     walk_access boolean,
                                                     ride_access boolean,
                                                     note        text,
                                                     CONSTRAINT ck_road_access_overrides_any CHECK (walk_access IS NOT NULL OR ride_access IS NOT NULL)
    );

ALTER TABLE road_segments DROP COLUMN length_m;
ALTER TABLE road_segments
    ADD COLUMN length_m double precision GENERATED ALWAYS AS (ST_Length(geom::geography)) STORED;

ALTER TABLE route_revisions DROP COLUMN length_m;
ALTER TABLE route_revisions
    ADD COLUMN length_m double precision GENERATED ALWAYS AS (ST_Length(path::geography)) STORED;

