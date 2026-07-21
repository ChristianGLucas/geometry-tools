package nodes;

import axiom.AxiomContext;
import gen.Messages.TwoGeometries;
import gen.Messages.Geometry;
import java.util.Map;

public class Difference {

    /**
     * Compute the set-theoretic difference (a MINUS b, the part of `a` not
     * in `b`) of two geometries. Order matters — Difference(a, b) generally
     * differs from Difference(b, a).
     */
    public static Geometry difference(AxiomContext ax, TwoGeometries input) {
        ax.log().info("difference handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry a = GeometryUtil.parse(input.getA());
            org.locationtech.jts.geom.Geometry b = GeometryUtil.parse(input.getB());
            return GeometryUtil.build(a.difference(b));
        } catch (GeometryUtil.GeometryOpException e) {
            return GeometryUtil.errorGeometry(e);
        } catch (org.locationtech.jts.geom.TopologyException e) {
            return GeometryUtil.errorGeometry(GeometryUtil.err("TOPOLOGY_EXCEPTION", String.valueOf(e.getMessage())));
        }
    }
}
