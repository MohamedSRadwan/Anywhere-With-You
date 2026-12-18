ALTER TABLE route_revisions ADD COLUMN vehicle_type varchar(20);

UPDATE route_revisions r
SET vehicle_type = upper(v.code)
FROM vehicle_types v
WHERE v.id = r.vehicle_type_id;

ALTER TABLE route_revisions
    ALTER COLUMN vehicle_type SET NOT NULL,
    ADD CONSTRAINT ck_route_revisions_vehicle_type
        CHECK (vehicle_type IN ('MICROBUS', 'MINIVAN', 'BUS'));

DROP INDEX idx_route_revisions_vehicle_type_id;
ALTER TABLE route_revisions DROP COLUMN vehicle_type_id;
DROP TABLE vehicle_types;

CREATE INDEX idx_route_revisions_vehicle_type ON route_revisions (vehicle_type);
