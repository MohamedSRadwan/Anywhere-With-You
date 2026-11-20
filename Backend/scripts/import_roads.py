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


def main():
    load_dotenv(dotenv_path="../../.env")

    db = os.getenv("POSTGRES_DB")
    user = os.getenv("POSTGRES_USER")
    password = os.getenv("POSTGRES_PASSWORD")
    host = os.getenv("POSTGRES_HOST", "localhost")
    port = os.getenv("POSTGRES_PORT", "5432")

    missing = [
        name
        for name, value in [
            ("POSTGRES_DB", db),
            ("POSTGRES_USER", user),
            ("POSTGRES_PASSWORD", password),
        ]
        if not value
    ]
    if missing:
        raise RuntimeError(
            f"Missing required environment variables in .env: {', '.join(missing)}"
        )
    assert db is not None and user is not None and password is not None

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

        geom = f"LINESTRING({', '.join(f'{coordinate[0]} {coordinate[1]}' for coordinate in coordinates)})"

        rows.append((name, geom))

    sql = """
        INSERT INTO roads (name, geom)
        VALUES (%s, ST_GeomFromText(%s, 4326))
    """

    with psycopg.connect(
        f"postgresql://{quote_plus(user)}:{quote_plus(password)}"
        f"@{host}:{port}/{quote_plus(db)}"
    ) as conn:
        with conn.cursor() as cur:
            cur.executemany(sql, rows)
        conn.commit()

    print(f"Inserted {len(rows)} roads.")


if __name__ == "__main__":
    main()
