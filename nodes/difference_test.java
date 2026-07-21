package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.TwoGeometries;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.io.WKTReader;
import static org.junit.jupiter.api.Assertions.*;

public class DifferenceTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void overlappingSquares_differenceAreaIsThree_handComputed() throws Exception {
        // A minus B, where |A|=4 and |A intersect B|=1 -> |A - B| = 3.
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("POLYGON((0 0,2 0,2 2,0 2,0 0))"))
            .setB(wkt("POLYGON((1 1,3 1,3 3,1 3,1 1))"))
            .build();
        Geometry r = Difference.difference(ax, in);
        assertEquals("", r.getError().getCode());
        org.locationtech.jts.geom.Geometry parsed = new WKTReader().read(r.getWkt());
        assertEquals(3.0, parsed.getArea(), 1e-9);
    }

    @Test
    public void orderMatters_bMinusAAlsoAreaThree_butDifferentShape() throws Exception {
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("POLYGON((1 1,3 1,3 3,1 3,1 1))"))
            .setB(wkt("POLYGON((0 0,2 0,2 2,0 2,0 0))"))
            .build();
        Geometry r = Difference.difference(ax, in);
        org.locationtech.jts.geom.Geometry parsed = new WKTReader().read(r.getWkt());
        assertEquals(3.0, parsed.getArea(), 1e-9);
        // The two difference shapes are not the same region (disjoint corners).
        assertFalse(parsed.contains(new WKTReader().read("POINT(0.5 0.5)")));
    }
}
