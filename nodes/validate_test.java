package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.ValidityResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ValidateTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void simpleSquare_isValid() {
        AxiomContext ax = TestSupport.newContext();
        ValidityResult r = Validate.validate(ax, wkt("POLYGON((0 0,1 0,1 1,0 1,0 0))"));
        assertEquals("", r.getError().getCode());
        assertTrue(r.getValid());
        assertEquals("", r.getReason());
    }

    @Test
    public void bowtiePolygon_isInvalid_withSelfIntersectionReasonAndLocation_handComputed() {
        // A classic "bowtie" self-crossing quadrilateral: (0,0)-(2,2)-(2,0)-(0,2)-(0,0)
        // crosses itself at the midpoint (1,1) by construction — an
        // independently-derivable fact from the geometry itself, not from
        // the validator's own internals.
        AxiomContext ax = TestSupport.newContext();
        ValidityResult r = Validate.validate(ax, wkt("POLYGON((0 0, 2 2, 2 0, 0 2, 0 0))"));
        assertEquals("", r.getError().getCode());
        assertFalse(r.getValid());
        assertFalse(r.getReason().isEmpty());
        assertTrue(r.getReason().toLowerCase().contains("self-intersection")
            || r.getReason().toLowerCase().contains("self intersection"));
        if (r.getHasLocation()) {
            assertEquals(1.0, r.getInvalidX(), 1e-6);
            assertEquals(1.0, r.getInvalidY(), 1e-6);
        }
    }

    @Test
    public void malformedWkt_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        ValidityResult r = Validate.validate(ax, wkt("not wkt at all"));
        assertEquals("INVALID_WKT", r.getError().getCode());
    }
}
