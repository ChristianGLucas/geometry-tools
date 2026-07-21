package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.AreaResult;
import java.util.Map;

public class Area {

    /**
     * Compute the enclosed area of a Polygon or MultiPolygon (0 for a Point/
     * LineString), in the input's own planar coordinate units squared.
     */
    public static AreaResult area(AxiomContext ax, Geometry input) {
        ax.log().info("area handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry g = GeometryUtil.parse(input);
            return AreaResult.newBuilder().setArea(g.getArea()).build();
        } catch (GeometryUtil.GeometryOpException e) {
            return AreaResult.newBuilder().setError(GeometryUtil.toError(e)).build();
        }
    }
}
