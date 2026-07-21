package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.io.WKTReader;
import static org.junit.jupiter.api.Assertions.*;

public class ConvexHullTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void squareWithInteriorPoint_hullDropsInteriorPoint_handComputed() throws Exception {
        // 4 corners of a 4x4 square plus a point at the center — the hull
        // must be exactly the square (area 16 by the elementary base*height
        // formula) and the interior point must NOT survive onto the hull.
        AxiomContext ax = TestSupport.newContext();
        Geometry r = ConvexHull.convexHull(ax,
            wkt("MULTIPOINT((0 0),(4 0),(4 4),(0 4),(2 2))"));
        assertEquals("", r.getError().getCode());
        org.locationtech.jts.geom.Geometry hull = new WKTReader().read(r.getWkt());
        assertEquals("Polygon", hull.getGeometryType());
        assertEquals(16.0, hull.getArea(), 1e-9);
        for (org.locationtech.jts.geom.Coordinate c : hull.getCoordinates()) {
            assertFalse(c.x == 2.0 && c.y == 2.0, "interior point must not appear on the hull boundary");
        }
    }

    @Test
    public void emptyInput_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        Geometry r = ConvexHull.convexHull(ax, wkt("MULTIPOINT EMPTY"));
        assertEquals("EMPTY_GEOMETRY", r.getError().getCode());
    }
}
