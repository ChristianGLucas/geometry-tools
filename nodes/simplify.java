package nodes;

import axiom.AxiomContext;
import gen.Messages.SimplifyInput;
import gen.Messages.Geometry;
import org.locationtech.jts.simplify.DouglasPeuckerSimplifier;
import java.util.Map;

public class Simplify {

    /**
     * Simplify a LineString, Polygon, or their Multi-variants with the
     * Ramer-Douglas-Peucker algorithm at a caller-supplied distance
     * tolerance (>= 0). NOTE — this simplifier does not guarantee output
     * topology validity (rings can self-intersect at aggressive
     * tolerances); this matches the standard Douglas-Peucker algorithm's
     * documented behavior.
     */
    public static Geometry simplify(AxiomContext ax, SimplifyInput input) {
        ax.log().info("simplify handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry g = GeometryUtil.parse(input.getGeometry());
            double tolerance = input.getTolerance();
            if (!Double.isFinite(tolerance) || tolerance < 0) {
                throw GeometryUtil.err("INVALID_ARGUMENT", "tolerance must be finite and >= 0");
            }
            org.locationtech.jts.geom.Geometry simplified = DouglasPeuckerSimplifier.simplify(g, tolerance);
            return GeometryUtil.build(simplified);
        } catch (GeometryUtil.GeometryOpException e) {
            return GeometryUtil.errorGeometry(e);
        }
    }
}
