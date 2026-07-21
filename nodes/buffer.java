package nodes;

import axiom.AxiomContext;
import gen.Messages.BufferInput;
import gen.Messages.Geometry;
import java.util.Map;

public class Buffer {

    private static final int MAX_QUADRANT_SEGMENTS = 1_000;

    /**
     * Buffer a geometry by a fixed distance — grows a positive distance
     * outward (a Point becomes an approximated circle), shrinks a Polygon
     * inward for a negative distance (which can produce an empty geometry).
     * `quadrant_segments` controls round-join smoothness (0 = library
     * default of 8).
     */
    public static Geometry buffer(AxiomContext ax, BufferInput input) {
        ax.log().info("buffer handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry g = GeometryUtil.parse(input.getGeometry());
            double distance = input.getDistance();
            if (!Double.isFinite(distance)) {
                throw GeometryUtil.err("INVALID_ARGUMENT", "distance must be finite");
            }
            int quadrantSegments = input.getQuadrantSegments();
            if (quadrantSegments < 0 || quadrantSegments > MAX_QUADRANT_SEGMENTS) {
                throw GeometryUtil.err("INVALID_ARGUMENT",
                    "quadrant_segments must be between 0 and " + MAX_QUADRANT_SEGMENTS);
            }
            org.locationtech.jts.geom.Geometry result = quadrantSegments == 0
                ? g.buffer(distance)
                : g.buffer(distance, quadrantSegments);
            return GeometryUtil.build(result);
        } catch (GeometryUtil.GeometryOpException e) {
            return GeometryUtil.errorGeometry(e);
        }
    }
}
