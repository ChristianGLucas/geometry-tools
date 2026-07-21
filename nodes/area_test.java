package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.AreaResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AreaTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void unitSquare_areaIsOne_handComputed() {
        AxiomContext ax = TestSupport.newContext();
        AreaResult r = Area.area(ax, wkt("POLYGON((0 0,1 0,1 1,0 1,0 0))"));
        assertEquals("", r.getError().getCode());
        assertEquals(1.0, r.getArea(), 1e-9);
    }

    @Test
    public void rightTriangle_areaIsHalfBaseTimesHeight_handComputed() {
        // Right triangle, legs 4 and 3: area = 0.5 * 4 * 3 = 6, by the
        // elementary triangle-area formula (independent of the shoelace
        // implementation JTS actually uses internally).
        AxiomContext ax = TestSupport.newContext();
        AreaResult r = Area.area(ax, wkt("POLYGON((0 0,4 0,0 3,0 0))"));
        assertEquals("", r.getError().getCode());
        assertEquals(6.0, r.getArea(), 1e-9);
    }

    @Test
    public void lineString_areaIsZero() {
        AxiomContext ax = TestSupport.newContext();
        AreaResult r = Area.area(ax, wkt("LINESTRING(0 0, 5 5)"));
        assertEquals("", r.getError().getCode());
        assertEquals(0.0, r.getArea(), 1e-9);
    }

    @Test
    public void emptyInput_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        AreaResult r = Area.area(ax, Geometry.newBuilder().build());
        assertEquals("EMPTY_INPUT", r.getError().getCode());
    }

    @Test
    public void malformedWkt_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        AreaResult r = Area.area(ax, wkt("POLYGON(not valid wkt at all"));
        assertEquals("INVALID_WKT", r.getError().getCode());
        assertFalse(r.getError().getMessage().isEmpty());
    }

    @Test
    public void malformedGeojson_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        Geometry g = Geometry.newBuilder().setGeojson("{not json").build();
        AreaResult r = Area.area(ax, g);
        assertEquals("INVALID_GEOJSON", r.getError().getCode());
    }

    @Test
    public void tooManyVertices_returnsStructuredError_notCrash() {
        StringBuilder sb = new StringBuilder("LINESTRING(0 0");
        int n = 200_001; // one over the MAX_VERTICES cap
        for (int i = 1; i < n; i++) {
            sb.append(",").append(i).append(" 0");
        }
        sb.append(")");
        AxiomContext ax = TestSupport.newContext();
        AreaResult r = Area.area(ax, wkt(sb.toString()));
        assertEquals("TOO_MANY_VERTICES", r.getError().getCode());
    }

    @Test
    public void inputTooLarge_rejectedBeforeParsing_notCrash() {
        // A raw string over the byte cap must be rejected before any parse
        // attempt is even made — this is the "10M-vertex polygon must be
        // rejected, not OOM/hang" input-safety requirement.
        char[] filler = new char[GeometryUtil.MAX_INPUT_CHARS + 1];
        java.util.Arrays.fill(filler, 'A');
        AxiomContext ax = TestSupport.newContext();
        AreaResult r = Area.area(ax, wkt(new String(filler)));
        assertEquals("INPUT_TOO_LARGE", r.getError().getCode());
    }
}
