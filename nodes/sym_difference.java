package nodes;

import axiom.AxiomContext;
import gen.Messages.TwoGeometries;
import gen.Messages.Geometry;
import java.util.Map;

public class SymDifference {

    /**
     * Compute the symmetric difference (the region covered by exactly one
     * of the two geometries, i.e. (a union b) minus (a intersection b)).
     */
    public static Geometry symDifference(AxiomContext ax, TwoGeometries input) {
        ax.log().info("symDifference handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry a = GeometryUtil.parse(input.getA());
            org.locationtech.jts.geom.Geometry b = GeometryUtil.parse(input.getB());
            return GeometryUtil.build(a.symDifference(b));
        } catch (GeometryUtil.GeometryOpException e) {
            return GeometryUtil.errorGeometry(e);
        } catch (org.locationtech.jts.geom.TopologyException e) {
            return GeometryUtil.errorGeometry(GeometryUtil.err("TOPOLOGY_EXCEPTION", String.valueOf(e.getMessage())));
        }
    }
}
