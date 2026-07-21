package nodes;

import axiom.AxiomContext;
import gen.Messages.TwoGeometries;
import gen.Messages.Geometry;
import java.util.Map;

public class Union {

    /**
     * Compute the set-theoretic union (the region covered by either) of two
     * geometries.
     */
    public static Geometry union(AxiomContext ax, TwoGeometries input) {
        ax.log().info("union handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry a = GeometryUtil.parse(input.getA());
            org.locationtech.jts.geom.Geometry b = GeometryUtil.parse(input.getB());
            return GeometryUtil.build(a.union(b));
        } catch (GeometryUtil.GeometryOpException e) {
            return GeometryUtil.errorGeometry(e);
        } catch (org.locationtech.jts.geom.TopologyException e) {
            return GeometryUtil.errorGeometry(GeometryUtil.err("TOPOLOGY_EXCEPTION", String.valueOf(e.getMessage())));
        }
    }
}
