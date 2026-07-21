package nodes;

import axiom.AxiomContext;
import gen.Messages.TwoGeometries;
import gen.Messages.RelateResult;
import org.locationtech.jts.geom.IntersectionMatrix;
import java.util.Map;

public class Relate {

    /**
     * Test the full DE-9IM spatial relationship between two geometries in
     * one call — intersects, contains, within, disjoint, touches, overlaps,
     * crosses, topologically_equal — plus the raw DE-9IM intersection-matrix
     * string for custom pattern checks.
     */
    public static RelateResult relate(AxiomContext ax, TwoGeometries input) {
        ax.log().info("relate handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry a = GeometryUtil.parse(input.getA());
            org.locationtech.jts.geom.Geometry b = GeometryUtil.parse(input.getB());
            IntersectionMatrix m = a.relate(b);
            return RelateResult.newBuilder()
                .setIntersects(a.intersects(b))
                .setContains(a.contains(b))
                .setWithin(a.within(b))
                .setDisjoint(a.disjoint(b))
                .setTouches(a.touches(b))
                .setOverlaps(a.overlaps(b))
                .setCrosses(a.crosses(b))
                .setTopologicallyEqual(a.equalsTopo(b))
                .setDe9Im(m.toString())
                .build();
        } catch (GeometryUtil.GeometryOpException e) {
            return RelateResult.newBuilder().setError(GeometryUtil.toError(e)).build();
        }
    }
}
