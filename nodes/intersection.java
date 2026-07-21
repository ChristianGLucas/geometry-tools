package nodes;

import axiom.AxiomContext;
import gen.Messages.TwoGeometries;
import gen.Messages.Geometry;
import java.util.Map;

public class Intersection {

    /**
     * Compute the set-theoretic intersection (the region common to both) of
     * two geometries. Disjoint inputs yield an empty geometry, not an error.
     */
    public static Geometry intersection(AxiomContext ax, TwoGeometries input) {
        ax.log().info("intersection handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry a = GeometryUtil.parse(input.getA());
            org.locationtech.jts.geom.Geometry b = GeometryUtil.parse(input.getB());
            return GeometryUtil.build(a.intersection(b));
        } catch (GeometryUtil.GeometryOpException e) {
            return GeometryUtil.errorGeometry(e);
        } catch (org.locationtech.jts.geom.TopologyException e) {
            return GeometryUtil.errorGeometry(GeometryUtil.err("TOPOLOGY_EXCEPTION", String.valueOf(e.getMessage())));
        }
    }
}
