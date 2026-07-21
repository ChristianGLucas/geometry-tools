package nodes;

import axiom.AxiomContext;
import gen.Messages.BufferInput;
import gen.Messages.Geometry;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.io.WKTReader;
import static org.junit.jupiter.api.Assertions.*;

public class BufferTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void unitRadiusCircleAroundPoint_areaApproximatesPi_independentFormula() throws Exception {
        // Buffering a point by radius r approximates a circle; its true area
        // is pi*r^2 = pi for r=1 — a closed-form formula independent of
        // JTS's own polygonal offset-curve construction, so this is a real
        // independent-oracle check, not a round-trip through the same code.
        AxiomContext ax = TestSupport.newContext();
        BufferInput in = BufferInput.newBuilder().setGeometry(wkt("POINT(0 0)")).setDistance(1.0).build();
        Geometry r = Buffer.buffer(ax, in);
        assertEquals("", r.getError().getCode());
        org.locationtech.jts.geom.Geometry parsed = new WKTReader().read(r.getWkt());
        double area = parsed.getArea();
        assertTrue(area > 3.0 && area < Math.PI, "buffered-circle area " + area + " should approximate but stay under pi (inscribed polygon)");
    }

    @Test
    public void negativeDistance_shrinksPolygon_handComputed() throws Exception {
        // Shrinking a 10x10 square inward by 2 on every side leaves a 6x6
        // square, area 36, by elementary geometry.
        AxiomContext ax = TestSupport.newContext();
        BufferInput in = BufferInput.newBuilder()
            .setGeometry(wkt("POLYGON((0 0,10 0,10 10,0 10,0 0))"))
            .setDistance(-2.0)
            .build();
        Geometry r = Buffer.buffer(ax, in);
        assertEquals("", r.getError().getCode());
        org.locationtech.jts.geom.Geometry parsed = new WKTReader().read(r.getWkt());
        assertEquals(36.0, parsed.getArea(), 1e-6);
    }

    @Test
    public void invalidQuadrantSegments_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        BufferInput in = BufferInput.newBuilder()
            .setGeometry(wkt("POINT(0 0)")).setDistance(1.0).setQuadrantSegments(-5).build();
        Geometry r = Buffer.buffer(ax, in);
        assertEquals("INVALID_ARGUMENT", r.getError().getCode());
    }
}
