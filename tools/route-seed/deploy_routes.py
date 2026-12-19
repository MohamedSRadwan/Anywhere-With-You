#!/usr/bin/env python3
"""
Deploy routes_seed.sql (made by map_routes.py) into Postgres/PostGIS.

  export DATABASE_URL=postgresql://user:pass@localhost:5432/waslny
  python3 deploy_routes.py routes_seed.sql --dry-run   # run, verify, roll back
  python3 deploy_routes.py routes_seed.sql             # run and commit

Requires: pip install psycopg2-binary
The SQL file is idempotent, so re-running will not duplicate routes or stops.
"""
import argparse
import os
import sys

import psycopg2


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("sql_file", nargs="?", default="routes_seed.sql")
    ap.add_argument("--dsn", default=os.environ.get("DATABASE_URL"),
                    help="Postgres connection URL (default: $DATABASE_URL)")
    ap.add_argument("--dry-run", action="store_true", help="execute then roll back")
    args = ap.parse_args()

    if not args.dsn:
        sys.exit("Set DATABASE_URL or pass --dsn")

    with open(args.sql_file, encoding="utf-8") as f:
        script = f.read()
    # The script has its own BEGIN/COMMIT; strip them so this script controls the transaction.
    lines = [l for l in script.splitlines() if l.strip() not in ("BEGIN;", "COMMIT;")]
    script = "\n".join(lines)

    conn = psycopg2.connect(args.dsn)
    try:
        with conn.cursor() as cur:
            cur.execute("SELECT count(*) FROM route_revisions")
            before_r = cur.fetchone()[0]
            cur.execute("SELECT count(*) FROM landmarks WHERE category = 'STATION'")
            before_s = cur.fetchone()[0]

            cur.execute(script)  # no params -> '%' is not interpreted

            cur.execute("SELECT count(*) FROM route_revisions")
            after_r = cur.fetchone()[0]
            cur.execute("SELECT count(*) FROM landmarks WHERE category = 'STATION'")
            after_s = cur.fetchone()[0]
            cur.execute("""SELECT count(*) FROM routes
                           WHERE current_revision_id IS NULL AND archived_at IS NULL""")
            orphans = cur.fetchone()[0]

        print(f"route revisions: {before_r} -> {after_r} (+{after_r - before_r})")
        print(f"station landmarks: {before_s} -> {after_s} (+{after_s - before_s})")
        if orphans:
            print(f"WARNING: {orphans} active routes have no current_revision_id")

        if args.dry_run:
            conn.rollback()
            print("dry run: rolled back, nothing saved")
        else:
            conn.commit()
            print("committed")
    except Exception as e:
        conn.rollback()
        sys.exit(f"FAILED, rolled back: {e}")
    finally:
        conn.close()


if __name__ == "__main__":
    main()
