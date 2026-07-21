package nodes;

import axiom.AxiomContext;
import gen.Messages.PointInPolygonInput;
import gen.Messages.PointInPolygonResult;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import java.util.Map;

public class PointInPolygon {

    /**
     * Test whether a single (x, y) point lies inside a Polygon or
     * MultiPolygon. `boundary_is_inside` (default false) decides whether a
     * point exactly on the boundary counts as inside.
     */
    public static PointInPolygonResult pointInPolygon(AxiomContext ax, PointInPolygonInput input) {
        ax.log().info("pointInPolygon handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry polygon = GeometryUtil.parse(input.getPolygon());
            String type = polygon.getGeometryType();
            if (!"Polygon".equals(type) && !"MultiPolygon".equals(type)) {
                throw GeometryUtil.err("UNSUPPORTED_GEOMETRY_TYPE", "expected a Polygon or MultiPolygon, got " + type);
            }
            double x = input.getX();
            double y = input.getY();
            if (!Double.isFinite(x) || !Double.isFinite(y)) {
                throw GeometryUtil.err("NON_FINITE_COORD", "query point has a NaN/Infinite coordinate");
            }
            GeometryFactory factory = polygon.getFactory();
            Point point = factory.createPoint(new Coordinate(x, y));
            boolean inside = input.getBoundaryIsInside() ? polygon.covers(point) : polygon.contains(point);
            return PointInPolygonResult.newBuilder().setInside(inside).build();
        } catch (GeometryUtil.GeometryOpException e) {
            return PointInPolygonResult.newBuilder().setError(GeometryUtil.toError(e)).build();
        }
    }
}
