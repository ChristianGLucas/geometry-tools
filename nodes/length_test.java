package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.LengthResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LengthTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void threeFourFiveTriangleLeg_lengthIsFive_handComputed() {
        // sqrt(3^2 + 4^2) = 5, the classic 3-4-5 right triangle — an
        // independent formula check, not a round-trip through JTS itself.
        AxiomContext ax = TestSupport.newContext();
        LengthResult r = Length.length(ax, wkt("LINESTRING(0 0, 3 4)"));
        assertEquals("", r.getError().getCode());
        assertEquals(5.0, r.getLength(), 1e-9);
    }

    @Test
    public void unitSquare_perimeterIsFour_handComputed() {
        AxiomContext ax = TestSupport.newContext();
        LengthResult r = Length.length(ax, wkt("POLYGON((0 0,1 0,1 1,0 1,0 0))"));
        assertEquals("", r.getError().getCode());
        assertEquals(4.0, r.getLength(), 1e-9);
    }

    @Test
    public void point_lengthIsZero() {
        AxiomContext ax = TestSupport.newContext();
        LengthResult r = Length.length(ax, wkt("POINT(5 5)"));
        assertEquals("", r.getError().getCode());
        assertEquals(0.0, r.getLength(), 1e-9);
    }

    @Test
    public void malformedWkt_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        LengthResult r = Length.length(ax, wkt("LINESTRING(garbage)"));
        assertEquals("INVALID_WKT", r.getError().getCode());
    }
}
