package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import java.util.Map;

public class ConvexHull {

    /**
     * Compute the convex hull of a geometry's point set (works on a Point,
     * MultiPoint, LineString, Polygon, or GeometryCollection), returned as a
     * Polygon (or LineString/Point for degenerate inputs of 2 or 1 distinct
     * points).
     */
    public static Geometry convexHull(AxiomContext ax, Geometry input) {
        ax.log().info("convexHull handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry g = GeometryUtil.parse(input);
            if (g.isEmpty()) {
                throw GeometryUtil.err("EMPTY_GEOMETRY", "cannot compute a convex hull for an empty geometry");
            }
            return GeometryUtil.build(g.convexHull());
        } catch (GeometryUtil.GeometryOpException e) {
            return GeometryUtil.errorGeometry(e);
        }
    }
}
