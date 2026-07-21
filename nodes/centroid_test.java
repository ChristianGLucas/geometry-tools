package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.io.WKTReader;
import static org.junit.jupiter.api.Assertions.*;

public class CentroidTest {

    private static Geometry wkt(String w) {
        return Geometry.newBuilder().setWkt(w).build();
    }

    @Test
    public void symmetricSquare_centroidIsMidpoint_handComputed() throws Exception {
        AxiomContext ax = TestSupport.newContext();
        Geometry r = Centroid.centroid(ax, wkt("POLYGON((0 0,2 0,2 2,0 2,0 0))"));
        assertEquals("", r.getError().getCode());
        assertFalse(r.getWkt().isEmpty());
        org.locationtech.jts.geom.Geometry parsed = new WKTReader().read(r.getWkt());
        assertEquals("Point", parsed.getGeometryType());
        assertEquals(1.0, parsed.getCoordinate().x, 1e-9);
        assertEquals(1.0, parsed.getCoordinate().y, 1e-9);
        // Composability: the geojson representation must round-trip to the
        // same point too.
        assertFalse(r.getGeojson().isEmpty());
        org.locationtech.jts.geom.Geometry viaGeojson =
            new org.locationtech.jts.io.geojson.GeoJsonReader().read(r.getGeojson());
        assertEquals(1.0, viaGeojson.getCoordinate().x, 1e-9);
        assertEquals(1.0, viaGeojson.getCoordinate().y, 1e-9);
    }

    @Test
    public void emptyGeometryCollection_returnsStructuredError_notCrash() {
        AxiomContext ax = TestSupport.newContext();
        Geometry r = Centroid.centroid(ax, wkt("GEOMETRYCOLLECTION EMPTY"));
        assertEquals("EMPTY_GEOMETRY", r.getError().getCode());
    }
}
