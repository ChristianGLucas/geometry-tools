package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.TwoGeometries;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.io.WKTReader;
import static org.junit.jupiter.api.Assertions.*;

public class UnionTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void overlappingSquares_unionAreaBySetInclusionExclusion_handComputed() throws Exception {
        // |A union B| = |A| + |B| - |A intersect B| = 4 + 4 - 1 = 7, the
        // inclusion-exclusion principle applied by hand to the same two
        // squares used in the intersection test.
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("POLYGON((0 0,2 0,2 2,0 2,0 0))"))
            .setB(wkt("POLYGON((1 1,3 1,3 3,1 3,1 1))"))
            .build();
        Geometry r = Union.union(ax, in);
        assertEquals("", r.getError().getCode());
        org.locationtech.jts.geom.Geometry parsed = new WKTReader().read(r.getWkt());
        assertEquals(7.0, parsed.getArea(), 1e-9);
    }

    @Test
    public void malformedInput_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("garbage"))
            .setB(wkt("POINT(0 0)"))
            .build();
        Geometry r = Union.union(ax, in);
        assertEquals("INVALID_WKT", r.getError().getCode());
    }
}
