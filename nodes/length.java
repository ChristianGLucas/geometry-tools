package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.LengthResult;
import java.util.Map;

public class Length {

    /**
     * Compute the total length of a LineString/MultiLineString, the
     * perimeter of a Polygon's rings, or 0 for a Point, in the input's own
     * planar units.
     */
    public static LengthResult length(AxiomContext ax, Geometry input) {
        ax.log().info("length handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry g = GeometryUtil.parse(input);
            return LengthResult.newBuilder().setLength(g.getLength()).build();
        } catch (GeometryUtil.GeometryOpException e) {
            return LengthResult.newBuilder().setError(GeometryUtil.toError(e)).build();
        }
    }
}
