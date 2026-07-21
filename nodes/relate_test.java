package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.TwoGeometries;
import gen.Messages.RelateResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RelateTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void overlappingSquares_relateMatchesHandAnalysis() {
        // A = [0,2]x[0,2], B = [1,3]x[1,3]: they share exactly the [1,2]x[1,2]
        // square as interior-interior intersection with points of each
        // outside the other -> textbook "overlaps", not contains/within/touches.
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("POLYGON((0 0,2 0,2 2,0 2,0 0))"))
            .setB(wkt("POLYGON((1 1,3 1,3 3,1 3,1 1))"))
            .build();
        RelateResult r = Relate.relate(ax, in);
        assertEquals("", r.getError().getCode());
        assertTrue(r.getIntersects());
        assertTrue(r.getOverlaps());
        assertFalse(r.getDisjoint());
        assertFalse(r.getContains());
        assertFalse(r.getWithin());
        assertFalse(r.getTouches());
        assertFalse(r.getTopologicallyEqual());
        assertEquals(9, r.getDe9Im().length());
    }

    @Test
    public void farApartSquares_areDisjoint_handComputed() {
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("POLYGON((0 0,1 0,1 1,0 1,0 0))"))
            .setB(wkt("POLYGON((100 100,101 100,101 101,100 101,100 100))"))
            .build();
        RelateResult r = Relate.relate(ax, in);
        assertTrue(r.getDisjoint());
        assertFalse(r.getIntersects());
        assertFalse(r.getOverlaps());
    }

    @Test
    public void identicalPolygons_areTopologicallyEqual() {
        AxiomContext ax = TestSupport.newContext();
        String square = "POLYGON((0 0,1 0,1 1,0 1,0 0))";
        TwoGeometries in = TwoGeometries.newBuilder().setA(wkt(square)).setB(wkt(square)).build();
        RelateResult r = Relate.relate(ax, in);
        assertTrue(r.getTopologicallyEqual());
        assertTrue(r.getContains());
        assertTrue(r.getWithin());
    }

    @Test
    public void malformedInput_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("not wkt"))
            .setB(wkt("POINT(0 0)"))
            .build();
        RelateResult r = Relate.relate(ax, in);
        assertEquals("INVALID_WKT", r.getError().getCode());
    }
}
