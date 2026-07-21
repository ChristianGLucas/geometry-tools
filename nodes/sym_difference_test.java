package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.TwoGeometries;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.io.WKTReader;
import static org.junit.jupiter.api.Assertions.*;

public class SymDifferenceTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void overlappingSquares_symDifferenceAreaIsSix_handComputed() throws Exception {
        // |A| + |B| - 2*|A intersect B| = 4 + 4 - 2*1 = 6.
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("POLYGON((0 0,2 0,2 2,0 2,0 0))"))
            .setB(wkt("POLYGON((1 1,3 1,3 3,1 3,1 1))"))
            .build();
        Geometry r = SymDifference.symDifference(ax, in);
        assertEquals("", r.getError().getCode());
        org.locationtech.jts.geom.Geometry parsed = new WKTReader().read(r.getWkt());
        assertEquals(6.0, parsed.getArea(), 1e-9);
    }

    @Test
    public void identicalGeometries_symDifferenceIsEmpty() {
        AxiomContext ax = TestSupport.newContext();
        String square = "POLYGON((0 0,1 0,1 1,0 1,0 0))";
        TwoGeometries in = TwoGeometries.newBuilder().setA(wkt(square)).setB(wkt(square)).build();
        Geometry r = SymDifference.symDifference(ax, in);
        assertEquals("", r.getError().getCode());
        assertTrue(r.getWkt().toUpperCase().contains("EMPTY"));
    }
}
