package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.BoundingBoxResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BoundingBoxTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void threePointLine_bboxMatchesMinMax_handComputed() {
        AxiomContext ax = TestSupport.newContext();
        BoundingBoxResult r = BoundingBox.boundingBox(ax, wkt("LINESTRING(0 0, 5 5, -2 3)"));
        assertEquals("", r.getError().getCode());
        assertEquals(-2.0, r.getMinX(), 1e-9);
        assertEquals(0.0, r.getMinY(), 1e-9);
        assertEquals(5.0, r.getMaxX(), 1e-9);
        assertEquals(5.0, r.getMaxY(), 1e-9);
        assertFalse(r.getEnvelope().getWkt().isEmpty());
    }

    @Test
    public void emptyInput_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        BoundingBoxResult r = BoundingBox.boundingBox(ax, Geometry.newBuilder().build());
        assertEquals("EMPTY_INPUT", r.getError().getCode());
    }
}
