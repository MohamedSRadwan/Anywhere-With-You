# /// script
# requires-python = ">=3.12"
# dependencies = [
#     "psycopg[binary,pool]>=3.3.9",
#     "python-dotenv>=1.2.4",
# ]
# ///
import json
import os
from urllib.parse import quote_plus

import psycopg
from dotenv import load_dotenv

GEOJSON_PATH = "roads.geojson"

ROAD_TYPE_MAPPING = {
    "motorway": "MOTORWAY",
    "motorway_link": "MOTORWAY",
    "trunk": "TRUNK",
    "trunk_link": "TRUNK",
    "primary": "PRIMARY",
    "primary_link": "PRIMARY",
    "secondary": "SECONDARY",
    "secondary_link": "SECONDARY",
    "tertiary": "TERTIARY",
    "tertiary_link": "TERTIARY",
    "unclassified": "UNCLASSIFIED",
    "road": "UNCLASSIFIED",
    "residential": "RESIDENTIAL",
    "living_street": "RESIDENTIAL",
    "passing_place": "UNCLASSIFIED",
    "service": "SERVICE",
    "parking_aisle": "SERVICE",
    "driveway": "SERVICE",
    "bus_guideway": "SERVICE",
    "busway": "SERVICE",
    "escape": "SERVICE",
    "emergency_bay": "SERVICE",
    "emergency_access": "SERVICE",
    "pedestrian": "PEDESTRIAN",
    "footway": "PEDESTRIAN",
    "sidewalk": "PEDESTRIAN",
    "crossing": "PEDESTRIAN",
    "steps": "PEDESTRIAN",
    "cycleway": "PEDESTRIAN",
    "bridleway": "PEDESTRIAN",
    "path": "PEDESTRIAN",
    "corridor": "PEDESTRIAN",
    "platform": "PEDESTRIAN",
    "elevator": "PEDESTRIAN",
    "track": "OTHER",
    "raceway": "OTHER",
    "rest_area": "OTHER",
    "services": "OTHER",
    "disused": "OTHER",
    "dismantled": "OTHER",
    "razed": "OTHER",
    "planned": "OTHER",
    "proposed": "OTHER",
    "construction": "OTHER",
}


def normalize_road_type(highway):
    if not isinstance(highway, str):
        return "UNCLASSIFIED"

    value = highway.strip().lower()
    if value in ROAD_TYPE_MAPPING:
        return ROAD_TYPE_MAPPING[value]

    return "OTHER"


def jdbc_to_psycopg_uri(url: str, username: str, password: str) -> str:
    if not url.startswith("jdbc:postgresql://"):
        raise ValueError(f"Unsupported SPRING_DATASOURCE_URL format: {url}")

    uri = url.removeprefix("jdbc:")
    scheme, rest = uri.split("://", 1)
    if "@" not in rest:
        uri = f"{scheme}://{quote_plus(username)}:{quote_plus(password)}@{rest}"

    return uri


def main():
    load_dotenv(dotenv_path="../.env")

    url = os.getenv("SPRING_DATASOURCE_URL")
    username = os.getenv("SPRING_DATASOURCE_USERNAME")
    password = os.getenv("SPRING_DATASOURCE_PASSWORD")

    missing = [
        name
        for name, value in [
            ("SPRING_DATASOURCE_URL", url),
            ("SPRING_DATASOURCE_USERNAME", username),
            ("SPRING_DATASOURCE_PASSWORD", password),
        ]
        if not value
    ]
    if missing:
        raise RuntimeError(
            f"Missing required environment variables in .env: {', '.join(missing)}"
        )
    assert url is not None and username is not None and password is not None

    conninfo = jdbc_to_psycopg_uri(url, username, password)

    with open(GEOJSON_PATH, "r", encoding="utf-8") as f:
        data = json.load(f)

    rows = []
    for feature in data.get("features", []):
        geometry = feature.get("geometry") or {}
        if geometry.get("type") != "LineString":
            continue

        coordinates = geometry.get("coordinates") or []
        if len(coordinates) < 2:
            continue

        properties = feature.get("properties") or {}
        name = properties.get("name")
        name = (
            name.strip() if isinstance(name, str) and name.strip() else "Unnamed Road"
        )

        highway = properties.get("highway")
        road_type = normalize_road_type(highway)

        geom = f"LINESTRING({', '.join(f'{coordinate[0]} {coordinate[1]}' for coordinate in coordinates)})"

        rows.append((name, geom, road_type))

    sql = """
        INSERT INTO roads (name, geom, type)
        VALUES (%s, ST_GeomFromText(%s, 4326), %s)
    """

    with psycopg.connect(conninfo) as conn:
        with conn.cursor() as cur:
            cur.executemany(sql, rows)
        conn.commit()

    print(f"Inserted {len(rows)} roads.")


if __name__ == "__main__":
    main()
