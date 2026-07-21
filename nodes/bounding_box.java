package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.BoundingBoxResult;
import org.locationtech.jts.geom.Envelope;
import org.locationtech.jts.geom.GeometryFactory;
import java.util.Map;

public class BoundingBox {

    /**
     * Compute the axis-aligned bounding box (envelope) of a geometry —
     * min/max x and y, plus the same box re-expressed as a Polygon geometry
     * for direct chaining into another node.
     */
    public static BoundingBoxResult boundingBox(AxiomContext ax, Geometry input) {
        ax.log().info("boundingBox handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry g = GeometryUtil.parse(input);
            if (g.isEmpty()) {
                throw GeometryUtil.err("EMPTY_GEOMETRY", "cannot compute a bounding box for an empty geometry");
            }
            Envelope env = g.getEnvelopeInternal();
            org.locationtech.jts.geom.Geometry envGeom = new GeometryFactory().toGeometry(env);
            return BoundingBoxResult.newBuilder()
                .setMinX(env.getMinX())
                .setMinY(env.getMinY())
                .setMaxX(env.getMaxX())
                .setMaxY(env.getMaxY())
                .setEnvelope(GeometryUtil.build(envGeom))
                .build();
        } catch (GeometryUtil.GeometryOpException e) {
            return BoundingBoxResult.newBuilder().setError(GeometryUtil.toError(e)).build();
        }
    }
}
