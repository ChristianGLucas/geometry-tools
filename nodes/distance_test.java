package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.TwoGeometries;
import gen.Messages.DistanceResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DistanceTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void threeFourFivePoints_distanceIsFive_handComputed() {
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("POINT(0 0)")).setB(wkt("POINT(3 4)")).build();
        DistanceResult r = Distance.distance(ax, in);
        assertEquals("", r.getError().getCode());
        assertEquals(5.0, r.getDistance(), 1e-9);
    }

    @Test
    public void overlappingGeometries_distanceIsZero() {
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("POLYGON((0 0,2 0,2 2,0 2,0 0))"))
            .setB(wkt("POLYGON((1 1,3 1,3 3,1 3,1 1))"))
            .build();
        DistanceResult r = Distance.distance(ax, in);
        assertEquals(0.0, r.getDistance(), 1e-9);
    }

    @Test
    public void emptyGeometry_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        TwoGeometries in = TwoGeometries.newBuilder()
            .setA(wkt("POINT EMPTY")).setB(wkt("POINT(0 0)")).build();
        DistanceResult r = Distance.distance(ax, in);
        assertEquals("EMPTY_GEOMETRY", r.getError().getCode());
    }
}
