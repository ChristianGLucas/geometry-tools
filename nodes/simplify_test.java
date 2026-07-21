package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.SimplifyInput;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.io.WKTReader;
import static org.junit.jupiter.api.Assertions.*;

public class SimplifyTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void nearlyCollinearMidpoint_isDropped_handComputed() throws Exception {
        // The middle vertex (5, 0.01) is only 0.01 away from the straight
        // line through (0,0)-(10,0) — well under tolerance 1 — so
        // Douglas-Peucker must drop it, leaving a 2-point line.
        AxiomContext ax = TestSupport.newContext();
        SimplifyInput in = SimplifyInput.newBuilder()
            .setGeometry(wkt("LINESTRING(0 0, 5 0.01, 10 0)"))
            .setTolerance(1.0)
            .build();
        Geometry r = Simplify.simplify(ax, in);
        assertEquals("", r.getError().getCode());
        org.locationtech.jts.geom.Geometry parsed = new WKTReader().read(r.getWkt());
        assertEquals(2, parsed.getNumPoints());
    }

    @Test
    public void zeroTolerance_keepsAllVertices() throws Exception {
        AxiomContext ax = TestSupport.newContext();
        SimplifyInput in = SimplifyInput.newBuilder()
            .setGeometry(wkt("LINESTRING(0 0, 5 5, 10 0)"))
            .setTolerance(0.0)
            .build();
        Geometry r = Simplify.simplify(ax, in);
        org.locationtech.jts.geom.Geometry parsed = new WKTReader().read(r.getWkt());
        assertEquals(3, parsed.getNumPoints());
    }

    @Test
    public void negativeTolerance_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        SimplifyInput in = SimplifyInput.newBuilder()
            .setGeometry(wkt("LINESTRING(0 0, 1 1)"))
            .setTolerance(-1.0)
            .build();
        Geometry r = Simplify.simplify(ax, in);
        assertEquals("INVALID_ARGUMENT", r.getError().getCode());
    }
}
