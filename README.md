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

## Use it from your agent or app

Every node in this package is a **live, auto-scaling API endpoint** on the
[Axiom](https://axiomide.com) marketplace — call it from an AI agent or your own
code, with nothing to self-host.

**📦 See it on the marketplace:**
https://dev.axiomide.com/marketplace/christiangeorgelucas/geometry-tools@0.1.1

**Hook it up to an AI agent (MCP).** Add Axiom's hosted MCP server to any MCP
client and every node becomes a typed tool your agent can call — search the
catalog, inspect a schema, and invoke it directly.

```bash
# Claude Code
claude mcp add --transport http axiom https://api.axiomide.com/mcp \
  --header "Authorization: Bearer $AXIOM_API_KEY"
```

Claude Desktop, Cursor, or any config-based client:

```json
{
  "mcpServers": {
    "axiom": {
      "type": "http",
      "url": "https://api.axiomide.com/mcp",
      "headers": { "Authorization": "Bearer YOUR_AXIOM_API_KEY" }
    }
  }
}
```

**Call it from the CLI.**

```bash
axiom invoke christiangeorgelucas/geometry-tools/Area --input '{ ... }'
```

**Call it over HTTP.**

```bash
curl -X POST https://api.axiomide.com/invocations/v1/nodes/christiangeorgelucas/geometry-tools/0.1.1/Area \
  -H "Authorization: Bearer $AXIOM_API_KEY" \
  -H 'Content-Type: application/json' \
  -d '{ ... }'
```

> Input/output schema for each node is on the marketplace page above, or via
> `axiom inspect node christiangeorgelucas/geometry-tools/Area`.

### Get started free

Install the CLI:

```bash
# macOS / Linux — Homebrew
brew install axiomide/tap/axiom

# macOS / Linux — install script
curl -fsSL https://raw.githubusercontent.com/AxiomIDE/axiom-releases/main/install.sh | sh
```

**Windows:** download the `windows/amd64` `.zip` from the
[releases page](https://github.com/AxiomIDE/axiom-releases/releases), unzip it,
and put `axiom.exe` on your `PATH`.

Then `axiom version` to verify, `axiom login` (GitHub or Google) to authenticate,
and create an API key under **Console → API Keys**. Docs and sign-up at
**[axiomide.com](https://axiomide.com)**.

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

## Malformed input

Every node decodes its `Geometry` input through one shared helper. Malformed
WKT/GeoJSON — including adversarially deep nesting — is always caught and
returned as a structured `GeometryError`, never a crash.

## License

MIT. See [LICENSE](./LICENSE).
