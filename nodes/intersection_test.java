package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.TwoGeometries;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.io.WKTReader;
import static org.junit.jupiter.api.Assertions.*;

public class IntersectionTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void overlappingSquares_intersectionAreaIsOne_handComputed() throws Exception {
        // A = [0,2]x[0,2], B = [1,3]x[1,3] -> intersection is exactly the
        // [1,2]x[1,2] unit square, area 1, by hand-drawn geometry.
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("POLYGON((0 0,2 0,2 2,0 2,0 0))"))
            .setB(wkt("POLYGON((1 1,3 1,3 3,1 3,1 1))"))
            .build();
        Geometry r = Intersection.intersection(ax, in);
        assertEquals("", r.getError().getCode());
        org.locationtech.jts.geom.Geometry parsed = new WKTReader().read(r.getWkt());
        assertEquals(1.0, parsed.getArea(), 1e-9);
    }

    @Test
    public void disjointGeometries_yieldEmptyGeometry_notError() {
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("POLYGON((0 0,1 0,1 1,0 1,0 0))"))
            .setB(wkt("POLYGON((10 10,11 10,11 11,10 11,10 10))"))
            .build();
        Geometry r = Intersection.intersection(ax, in);
        assertEquals("", r.getError().getCode());
        assertTrue(r.getWkt().toUpperCase().contains("EMPTY"));
    }
}
