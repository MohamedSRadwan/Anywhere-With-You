#!/usr/bin/env python3
"""
Map-match route_revisions.path onto road_segments and fill route_revision_segments.

Run order:  OSM import (osm.dry-run=false)  ->  routes_seed.sql  ->  this script  ->  restart backend
(RoutingGraphProvider only builds the graph at startup.)

  export DATABASE_URL=postgresql://user:pass@localhost:5432/dbname
  python3 match_routes.py --dry-run          # match, report, roll back
  python3 match_routes.py                    # match unmatched APPROVED revisions and commit
  python3 match_routes.py --redo             # re-match everything
  python3 match_routes.py --revision 12 13   # only these revisions

Requires: pip install psycopg2-binary

How it works
  1. Densify each path to a point every --step metres (PostGIS ST_Segmentize).
  2. Candidate segments per point: ride-accessible segments within --radius metres.
  3. Viterbi over states (segment, direction). Cost = distance to the segment plus penalties for
     jumping to an unconnected segment, driving backwards along a segment, or U-turning.
     One-way roads are only allowed in their stored direction.
  4. Consecutive points on one state become one run. Run boundaries are snapped to junction nodes
     (the builder links consecutive segments only when end node == start node). Only the first run's
     start and the last run's end keep partial fractions.
  5. If two runs are not connected, a bounded shortest path over segments fills the gap.
  6. Fractions are stored the way RoutingGraphBuilder expects: in route direction, from < to; a
     segment travelled against its stored direction gets reversed=true, from=1-road_end, to=1-road_start.
"""
import argparse
import heapq
import os
import sys
from collections import defaultdict

import psycopg2

SIGMA_M = 8.0
UTURN_COST = 8.0
BACKWARD_COST = 6.0
JUMP_COST = 20.0
MIN_PARTIAL_M = 2.0
INF = float("inf")


class MatchError(Exception):
    pass


# ---------------------------------------------------------------- network ----

def load_network(cur):
    """segs[id] = (from_node, to_node, oneway, length_m); out[node] = [(seg, dir, other_node)]."""
    cur.execute("""
        SELECT s.id, s.from_node_id, s.to_node_id, r.oneway, s.length_m
        FROM road_segments s JOIN roads r ON r.id = s.road_id
        WHERE r.ride_access""")
    segs = {}
    out = defaultdict(list)
    for sid, a, b, oneway, length in cur.fetchall():
        segs[sid] = (a, b, bool(oneway), float(length))
        out[a].append((sid, 1, b))
        if not oneway:
            out[b].append((sid, -1, a))
    return segs, out


def start_node(segs, seg, d):
    a, b = segs[seg][:2]
    return a if d == 1 else b


def end_node(segs, seg, d):
    a, b = segs[seg][:2]
    return b if d == 1 else a


def shortest(out, segs, src, dst, limit):
    best = {src: 0.0}
    prev = {}
    heap = [(0.0, src)]
    while heap:
        d, u = heapq.heappop(heap)
        if u == dst:
            break
        if d > best.get(u, INF):
            continue
        for seg, dr, v in out.get(u, ()):
            nd = d + segs[seg][3]
            if nd <= limit and nd < best.get(v, INF):
                best[v] = nd
                prev[v] = (u, seg, dr)
                heapq.heappush(heap, (nd, v))
    if dst not in best:
        return None
    path = []
    u = dst
    while u != src:
        p, seg, dr = prev[u]
        path.append((seg, dr))
        u = p
    path.reverse()
    return path


# ---------------------------------------------------------------- matching ---

def transition(segs, p, q):
    seg1, d1, _, f1, _, len1 = p
    seg2, d2, _, f2, _, len2 = q
    if seg1 == seg2:
        if d1 == d2:
            return 0.0 if (f2 - f1) * d1 >= -1e-6 else BACKWARD_COST
        return UTURN_COST
    if end_node(segs, seg1, d1) == start_node(segs, seg2, d2):
        remaining = ((1 - f1) if d1 == 1 else f1) * len1
        entered = (f2 if d2 == 1 else (1 - f2)) * len2
        return 0.5 + max(0.0, remaining + entered - 12.0) / 10.0
    return JUMP_COST


def viterbi(layers, segs):
    cost = [s[4] for s in layers[0]]
    back = []
    for k in range(1, len(layers)):
        new, bp = [], []
        for q in layers[k]:
            best, bi = INF, 0
            for j, p in enumerate(layers[k - 1]):
                c = cost[j] + transition(segs, p, q)
                if c < best:
                    best, bi = c, j
            new.append(best + q[4])
            bp.append(bi)
        cost = new
        back.append(bp)
    idx = min(range(len(cost)), key=cost.__getitem__)
    chosen = [layers[-1][idx]]
    for k in range(len(layers) - 2, -1, -1):
        idx = back[k][idx]
        chosen.append(layers[k][idx])
    chosen.reverse()
    return chosen


def match(point_cands, segs, out, max_fill):
    """point_cands: per point a list of (seg_id, dist_m, frac). Returns (rows, info).
    rows: list of (seg_id, reversed, from_fraction, to_fraction, dir)."""
    layers = []
    for cands in point_cands:
        states = []
        for seg, dist, frac in cands:
            if seg not in segs:
                continue
            _, _, oneway, length = segs[seg]
            emis = 0.5 * (dist / SIGMA_M) ** 2
            states.append((seg, 1, dist, frac, emis, length))
            if not oneway:
                states.append((seg, -1, dist, frac, emis, length))
        if states:
            layers.append(states)
    if not layers:
        raise MatchError("no candidate segments at all")

    chosen = viterbi(layers, segs)
    maxdev = max(s[2] for s in chosen)

    runs = []
    for seg, d, dist, frac, _, _ in chosen:
        if runs and runs[-1]["seg"] == seg and runs[-1]["d"] == d:
            runs[-1]["end"] = frac
        else:
            runs.append({"seg": seg, "d": d, "start": frac, "end": frac})
    for r in runs:  # keep travel monotone inside a run
        if r["d"] == 1:
            r["end"] = max(r["end"], r["start"])
        else:
            r["end"] = min(r["end"], r["start"])

    # snap boundaries to junctions (a U-turn on one segment keeps its turning fraction)
    for r, n in zip(runs, runs[1:]):
        if r["seg"] == n["seg"]:
            n["start"] = r["end"]
        else:
            r["end"] = 1.0 if r["d"] == 1 else 0.0
            n["start"] = 0.0 if n["d"] == 1 else 1.0

    # bridge unconnected runs
    filled = 0
    full = [runs[0]]
    for n in runs[1:]:
        r = full[-1]
        if r["seg"] != n["seg"]:
            e, s = end_node(segs, r["seg"], r["d"]), start_node(segs, n["seg"], n["d"])
            if e != s:
                conn = shortest(out, segs, e, s, max_fill)
                if conn is None:
                    raise MatchError(f"gap between segment {r['seg']} and {n['seg']} (> {max_fill:.0f} m)")
                for seg, d in conn:
                    full.append({"seg": seg, "d": d,
                                 "start": 0.0 if d == 1 else 1.0,
                                 "end": 1.0 if d == 1 else 0.0})
                    filled += 1
        full.append(n)

    rows = []
    for idx, r in enumerate(full):
        length = segs[r["seg"]][3]
        # Only trim slivers at the very start/end. Dropping interior slivers (junctions are often
        # split into 1-2 m segments) would disconnect the chain and fail contiguity checks.
        is_end = idx == 0 or idx == len(full) - 1
        if is_end and abs(r["end"] - r["start"]) * length < MIN_PARTIAL_M and len(full) > 1:
            continue
        if r["d"] == 1:
            frm, to, rev = r["start"], r["end"], False
        else:
            frm, to, rev = 1 - r["start"], 1 - r["end"], True
        if to - frm <= 1e-6:
            continue
        rows.append((r["seg"], rev, max(0.0, frm), min(1.0, to), r["d"]))
    if not rows:
        raise MatchError("matched path has zero length")

    for p, q in zip(rows, rows[1:]):
        if p[0] == q[0] and p[4] != q[4]:
            continue
        if end_node(segs, p[0], p[4]) != start_node(segs, q[0], q[4]):
            raise MatchError(f"segments {p[0]} -> {q[0]} not contiguous after cleanup")

    return rows, {"maxdev": maxdev, "filled": filled, "points": len(layers)}


# ---------------------------------------------------------------- database ---

CAND_SQL = """
WITH pts AS (
    SELECT (dp).path[1] AS i, (dp).geom AS g
    FROM (SELECT ST_DumpPoints(ST_Segmentize(path::geography, %(step)s)::geometry) AS dp
          FROM route_revisions WHERE id = %(rid)s) x
)
SELECT p.i, s.id,
       ST_Distance(s.geom::geography, p.g::geography),
       ST_LineLocatePoint(s.geom, p.g)
FROM pts p
JOIN road_segments s ON ST_DWithin(s.geom::geography, p.g::geography, %(radius)s)
JOIN roads r ON r.id = s.road_id AND r.ride_access
ORDER BY p.i
"""


def fetch_candidates(cur, rid, step, radius):
    cur.execute("SELECT ST_NPoints(ST_Segmentize(path::geography, %s)::geometry) "
                "FROM route_revisions WHERE id = %s", (step, rid))
    total = cur.fetchone()[0]
    cur.execute(CAND_SQL, {"rid": rid, "step": step, "radius": radius})
    by_point = defaultdict(list)
    for i, seg, dist, frac in cur.fetchall():
        by_point[i].append((seg, float(dist), float(frac)))
    ordered = [by_point[i] for i in sorted(by_point)]
    return total, ordered


def write_rows(cur, rid, rows):
    cur.execute("DELETE FROM route_revision_segments WHERE revision_id = %s", (rid,))
    cur.executemany(
        "INSERT INTO route_revision_segments "
        "(revision_id, seq, segment_id, reversed, from_fraction, to_fraction) "
        "VALUES (%s, %s, %s, %s, %s, %s)",
        [(rid, seq, seg, rev, frm, to) for seq, (seg, rev, frm, to, _) in enumerate(rows)])
    cur.execute("UPDATE route_revisions SET segments_matched_at = now() WHERE id = %s", (rid,))


def main():
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    except AttributeError:
        pass

    ap = argparse.ArgumentParser()
    ap.add_argument("--dsn", default=os.environ.get("DATABASE_URL"))
    ap.add_argument("--dry-run", action="store_true", help="match and report, then roll back")
    ap.add_argument("--redo", action="store_true", help="also re-match revisions that already have segments_matched_at")
    ap.add_argument("--revision", type=int, nargs="*", help="only these revision ids")
    ap.add_argument("--status", nargs="*", default=["APPROVED"])
    ap.add_argument("--step", type=float, default=8.0, help="sample spacing in metres")
    ap.add_argument("--radius", type=float, default=20.0, help="candidate search radius in metres")
    ap.add_argument("--max-fill", type=float, default=250.0, help="longest gap to bridge, in metres")
    ap.add_argument("--max-no-candidate", type=float, default=0.25,
                    help="fail a revision if more than this share of points has no nearby segment")
    args = ap.parse_args()
    if not args.dsn:
        sys.exit("Set DATABASE_URL or pass --dsn")

    conn = psycopg2.connect(args.dsn)
    ok = failed = 0
    try:
        cur = conn.cursor()
        segs, out = load_network(cur)
        if not segs:
            sys.exit("road_segments has no ride-accessible rows. The OSM import has not persisted "
                     "(run it with osm.dry-run=false) before matching.")
        print(f"network: {len(segs)} ride-accessible segments")

        sql = ("SELECT id, coalesce(title_ar, title_en), length_m FROM route_revisions "
               "WHERE status = ANY(%s) AND path IS NOT NULL")
        params = [args.status]
        if not args.redo:
            sql += " AND segments_matched_at IS NULL"
        if args.revision:
            sql += " AND id = ANY(%s)"
            params.append(args.revision)
        cur.execute(sql + " ORDER BY id", params)
        revisions = cur.fetchall()
        print(f"revisions to match: {len(revisions)}\n")

        for rid, title, length_m in revisions:
            cur.execute("SAVEPOINT rev")
            try:
                total, point_cands = fetch_candidates(cur, rid, args.step, args.radius)
                missing = 1 - len(point_cands) / max(total, 1)
                if missing > args.max_no_candidate:
                    raise MatchError(f"{missing:.0%} of path points have no segment within "
                                     f"{args.radius:.0f} m (OSM extract may not cover this route)")
                rows, info = match(point_cands, segs, out, args.max_fill)
                matched_m = sum((to - frm) * segs[seg][3] for seg, _, frm, to, _ in rows)
                coverage = matched_m / length_m if length_m else 0.0
                write_rows(cur, rid, rows)
                cur.execute("RELEASE SAVEPOINT rev")
                flag = "" if 0.9 <= coverage <= 1.15 else "  <-- check coverage"
                print(f"OK    rev={rid:<4} {title}\n"
                      f"      points={total} no_candidate={missing:.1%} rows={len(rows)} "
                      f"bridged={info['filled']} max_dev={info['maxdev']:.1f}m "
                      f"coverage={coverage:.2f}{flag}")
                ok += 1
            except MatchError as e:
                cur.execute("ROLLBACK TO SAVEPOINT rev")
                print(f"FAIL  rev={rid:<4} {title}\n      {e}")
                failed += 1

        print(f"\nmatched {ok}, failed {failed}")
        if args.dry_run:
            conn.rollback()
            print("dry run: rolled back, nothing saved")
        else:
            conn.commit()
            print("committed. Restart the backend so RoutingGraphProvider rebuilds the graph.")
    except Exception as e:
        conn.rollback()
        sys.exit(f"FAILED, rolled back: {e}")
    finally:
        conn.close()


if __name__ == "__main__":
    main()
