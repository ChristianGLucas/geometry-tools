package nodes;

import axiom.AxiomContext;
import gen.Messages.TwoGeometries;
import gen.Messages.DistanceResult;
import java.util.Map;

public class Distance {

    /**
     * Compute the minimum Euclidean distance between two geometries (0 if
     * they touch, overlap, or one contains the other), in the input's own
     * planar units.
     */
    public static DistanceResult distance(AxiomContext ax, TwoGeometries input) {
        ax.log().info("distance handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry a = GeometryUtil.parse(input.getA());
            org.locationtech.jts.geom.Geometry b = GeometryUtil.parse(input.getB());
            if (a.isEmpty() || b.isEmpty()) {
                throw GeometryUtil.err("EMPTY_GEOMETRY", "cannot compute a distance to/from an empty geometry");
            }
            return DistanceResult.newBuilder().setDistance(a.distance(b)).build();
        } catch (GeometryUtil.GeometryOpException e) {
            return DistanceResult.newBuilder().setError(GeometryUtil.toError(e)).build();
        }
    }
}
