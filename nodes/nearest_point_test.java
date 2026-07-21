package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.NearestPointInput;
import gen.Messages.NearestPointResult;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.io.WKTReader;
import static org.junit.jupiter.api.Assertions.*;

public class NearestPointTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void perpendicularToSegment_nearestIsFootOfPerpendicular_handComputed() throws Exception {
        // A horizontal segment (0,0)-(10,0) and query point (5,5): the
        // nearest point on the segment is directly below at (5,0),
        // distance 5 — elementary perpendicular-distance geometry.
        AxiomContext ax = TestSupport.newContext();
        NearestPointInput in = NearestPointInput.newBuilder()
            .setGeometry(wkt("LINESTRING(0 0, 10 0)"))
            .setX(5).setY(5)
            .build();
        NearestPointResult r = NearestPoint.nearestPoint(ax, in);
        assertEquals("", r.getError().getCode());
        assertEquals(5.0, r.getDistance(), 1e-9);
        org.locationtech.jts.geom.Geometry pt = new WKTReader().read(r.getPoint().getWkt());
        assertEquals(5.0, pt.getCoordinate().x, 1e-9);
        assertEquals(0.0, pt.getCoordinate().y, 1e-9);
    }

    @Test
    public void queryPointInsidePolygon_nearestIsItself_distanceZero() {
        AxiomContext ax = TestSupport.newContext();
        NearestPointInput in = NearestPointInput.newBuilder()
            .setGeometry(wkt("POLYGON((0 0,10 0,10 10,0 10,0 0))"))
            .setX(5).setY(5)
            .build();
        NearestPointResult r = NearestPoint.nearestPoint(ax, in);
        assertEquals(0.0, r.getDistance(), 1e-9);
    }

    @Test
    public void emptyGeometry_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        NearestPointInput in = NearestPointInput.newBuilder()
            .setGeometry(wkt("LINESTRING EMPTY")).setX(0).setY(0).build();
        NearestPointResult r = NearestPoint.nearestPoint(ax, in);
        assertEquals("EMPTY_GEOMETRY", r.getError().getCode());
    }
}
