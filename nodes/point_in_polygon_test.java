package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.PointInPolygonInput;
import gen.Messages.PointInPolygonResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PointInPolygonTest {

    private static Geometry unitSquare() {
        return Geometry.newBuilder().setWkt("POLYGON((0 0,1 0,1 1,0 1,0 0))").build();
    }

    @Test
    public void interiorPoint_isInside_handComputed() {
        AxiomContext ax = TestSupport.newContext();
        PointInPolygonInput in = PointInPolygonInput.newBuilder()
            .setPolygon(unitSquare()).setX(0.5).setY(0.5).build();
        PointInPolygonResult r = PointInPolygon.pointInPolygon(ax, in);
        assertEquals("", r.getError().getCode());
        assertTrue(r.getInside());
    }

    @Test
    public void exteriorPoint_isOutside_handComputed() {
        AxiomContext ax = TestSupport.newContext();
        PointInPolygonInput in = PointInPolygonInput.newBuilder()
            .setPolygon(unitSquare()).setX(5).setY(5).build();
        PointInPolygonResult r = PointInPolygon.pointInPolygon(ax, in);
        assertEquals("", r.getError().getCode());
        assertFalse(r.getInside());
    }

    @Test
    public void boundaryPoint_defaultExcluded_optIncluded() {
        AxiomContext ax = TestSupport.newContext();
        PointInPolygonInput excl = PointInPolygonInput.newBuilder()
            .setPolygon(unitSquare()).setX(0.0).setY(0.5).build();
        assertFalse(PointInPolygon.pointInPolygon(ax, excl).getInside());

        PointInPolygonInput incl = PointInPolygonInput.newBuilder()
            .setPolygon(unitSquare()).setX(0.0).setY(0.5).setBoundaryIsInside(true).build();
        assertTrue(PointInPolygon.pointInPolygon(ax, incl).getInside());
    }

    @Test
    public void wrongGeometryType_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        Geometry line = Geometry.newBuilder().setWkt("LINESTRING(0 0, 1 1)").build();
        PointInPolygonInput in = PointInPolygonInput.newBuilder()
            .setPolygon(line).setX(0.5).setY(0.5).build();
        PointInPolygonResult r = PointInPolygon.pointInPolygon(ax, in);
        assertEquals("UNSUPPORTED_GEOMETRY_TYPE", r.getError().getCode());
    }
}
