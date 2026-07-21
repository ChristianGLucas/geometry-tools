package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import java.util.Map;

public class Centroid {

    /**
     * Compute the geometric centroid (center of mass of the geometry's
     * point set) as a Point geometry. EMPTY_GEOMETRY is returned for an
     * empty input geometry.
     */
    public static Geometry centroid(AxiomContext ax, Geometry input) {
        ax.log().info("centroid handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry g = GeometryUtil.parse(input);
            if (g.isEmpty()) {
                throw GeometryUtil.err("EMPTY_GEOMETRY", "cannot compute a centroid for an empty geometry");
            }
            org.locationtech.jts.geom.Point c = g.getCentroid();
            if (c == null || c.isEmpty()) {
                throw GeometryUtil.err("EMPTY_GEOMETRY", "centroid could not be computed");
            }
            return GeometryUtil.build(c);
        } catch (GeometryUtil.GeometryOpException e) {
            return GeometryUtil.errorGeometry(e);
        }
    }
}
