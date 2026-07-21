package nodes;

import axiom.AxiomContext;
import gen.Messages.NearestPointInput;
import gen.Messages.NearestPointResult;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.operation.distance.DistanceOp;
import java.util.Map;

public class NearestPoint {

    /**
     * Find the point ON a geometry nearest to a caller-supplied (x, y) query
     * point, plus the distance to it. For a geometry the query point is
     * already inside/on, the nearest point is the query point itself and
     * distance is 0.
     */
    public static NearestPointResult nearestPoint(AxiomContext ax, NearestPointInput input) {
        ax.log().info("nearestPoint handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry g = GeometryUtil.parse(input.getGeometry());
            if (g.isEmpty()) {
                throw GeometryUtil.err("EMPTY_GEOMETRY", "cannot find a nearest point on an empty geometry");
            }
            double x = input.getX();
            double y = input.getY();
            if (!Double.isFinite(x) || !Double.isFinite(y)) {
                throw GeometryUtil.err("NON_FINITE_COORD", "query point has a NaN/Infinite coordinate");
            }
            GeometryFactory factory = g.getFactory();
            Point queryPoint = factory.createPoint(new Coordinate(x, y));
            DistanceOp op = new DistanceOp(g, queryPoint);
            Coordinate[] nearest = op.nearestPoints();
            // nearest[0] is on g, nearest[1] is on queryPoint (i.e. the query point itself).
            Point nearestOnGeom = factory.createPoint(nearest[0]);
            return NearestPointResult.newBuilder()
                .setPoint(GeometryUtil.build(nearestOnGeom))
                .setDistance(op.distance())
                .build();
        } catch (GeometryUtil.GeometryOpException e) {
            return NearestPointResult.newBuilder().setError(GeometryUtil.toError(e)).build();
        }
    }
}
