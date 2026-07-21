# geometry-tools

Composable Axiom planar (abstract Cartesian x/y) computational-geometry nodes,
built for the Axiom marketplace.

Wraps the [JTS Topology Suite](https://github.com/locationtech/jts)
(`org.locationtech.jts`, dual-licensed EPL-2.0 / EDL-1.0 — EDL is the
permissive, BSD-style option this package consumes it under), the original
pure-Java computational-geometry engine that GEOS (and, transitively, Shapely)
was itself ported from. Every node is a pure, stateless, deterministic
input->output transform: no network, no wall-clock, no randomness.

Coordinates are plain **[x, y]** in the caller's own unit space — **not**
Earth latitude/longitude. For geodesic (WGS-84, Earth-surface) work, see
[`christiangeorgelucas/geo-tools`](https://github.com/ChristianGLucas/geo-tools)
instead. For 3D meshes, see
[`christiangeorgelucas/mesh-tools`](https://github.com/ChristianGLucas/mesh-tools).

Geometry flows between nodes as a single `Geometry` envelope carrying **both**
WKT and GeoJSON representations (set either on input; both come back on
output), so nodes chain directly.

## Nodes

| Node | What it does |
|---|---|
| `Area` | enclosed area of a Polygon/MultiPolygon |
| `Length` | length of a line, or perimeter of a polygon's rings |
| `Centroid` | geometric centroid as a Point |
| `BoundingBox` | axis-aligned bounding box (min/max x/y + an Envelope polygon) |
| `ConvexHull` | convex hull of a geometry's point set |
| `PointInPolygon` | test whether an (x, y) point lies inside a Polygon/MultiPolygon |
| `Relate` | the full DE-9IM predicate set in one call — intersects, contains, within, disjoint, touches, overlaps, crosses, topological equality, plus the raw DE-9IM matrix |
| `Intersection` | set-theoretic intersection of two geometries |
| `Union` | set-theoretic union of two geometries |
| `Difference` | set-theoretic difference (a minus b) |
| `SymDifference` | symmetric difference of two geometries |
| `Buffer` | buffer a geometry by a fixed distance (grow or, negative, shrink) |
| `Simplify` | Ramer-Douglas-Peucker simplification at a caller tolerance |
| `Distance` | minimum Euclidean distance between two geometries |
| `NearestPoint` | the point on a geometry nearest to a query point |
| `Validate` | topological validity check (OGC Simple Features), with a reason and location when invalid |

## Input safety

Every node decodes its `Geometry` input through one shared helper that bounds
both the raw WKT/GeoJSON text length and the parsed vertex count before doing
any real work, so a pathological payload (e.g. a "10-million-vertex polygon")
is rejected with a structured error instead of hanging or exhausting memory.
Malformed WKT/GeoJSON — including adversarially deep nesting — is always
caught and returned as a structured `GeometryError`, never a crash.

## License

MIT. See [LICENSE](./LICENSE).
