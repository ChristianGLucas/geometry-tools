package nodes;

import gen.Messages.Geometry;
import gen.Messages.GeometryError;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKTReader;
import org.locationtech.jts.io.WKTWriter;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.locationtech.jts.io.geojson.GeoJsonWriter;

/**
 * Shared boilerplate for every node in this package: decode a {@link Geometry}
 * envelope (WKT or GeoJSON) into a JTS {@link org.locationtech.jts.geom.Geometry},
 * bounding both the raw input size and the parsed vertex count so a caller
 * cannot drive a node into an OOM or a multi-minute parse with a pathological
 * payload; re-encode a JTS geometry back into the envelope's both
 * representations; and build structured {@link GeometryError}s.
 *
 * <p>Input-safety design: the byte-length cap is checked on the RAW wkt/geojson
 * string BEFORE any parsing happens (so a 10-million-vertex payload is rejected
 * on its text size, never allocated into coordinates), and the vertex-count cap
 * is re-checked on the PARSED geometry as a second, independent bound (a
 * pathological input could in principle encode many vertices compactly). Both
 * WKT and GeoJSON parsing failures — including a JVM StackOverflowError from
 * adversarially deep nesting — are caught and converted into a structured
 * error instead of crashing the node.
 */
final class GeometryUtil {
    private GeometryUtil() {}

    /** A caller-supplied wkt/geojson string may not exceed this many characters. */
    static final int MAX_INPUT_CHARS = 5_000_000;
    /** A parsed geometry may not have more than this many vertices. */
    static final int MAX_VERTICES = 200_000;

    private static final GeometryFactory FACTORY = new GeometryFactory(new PrecisionModel(), 0);

    /** Thrown internally to unwind straight to a structured GeometryError. */
    static final class GeometryOpException extends RuntimeException {
        final String code;

        GeometryOpException(String code, String message) {
            super(message);
            this.code = code;
        }
    }

    static GeometryOpException err(String code, String message) {
        return new GeometryOpException(code, message);
    }

    /** Decode a Geometry envelope into a JTS geometry, or throw a GeometryOpException. */
    static org.locationtech.jts.geom.Geometry parse(Geometry g) {
        if (g == null) {
            throw err("EMPTY_INPUT", "geometry not set");
        }
        String wkt = g.getWkt();
        String geojson = g.getGeojson();
        boolean hasWkt = wkt != null && !wkt.isEmpty();
        boolean hasGeojson = geojson != null && !geojson.isEmpty();
        if (!hasWkt && !hasGeojson) {
            throw err("EMPTY_INPUT", "neither wkt nor geojson is set");
        }

        org.locationtech.jts.geom.Geometry parsed;
        if (hasWkt) {
            if (wkt.length() > MAX_INPUT_CHARS) {
                throw err("INPUT_TOO_LARGE", "wkt is " + wkt.length() + " chars, exceeds cap of " + MAX_INPUT_CHARS);
            }
            try {
                parsed = new WKTReader(FACTORY).read(wkt);
            } catch (ParseException e) {
                throw err("INVALID_WKT", String.valueOf(e.getMessage()));
            } catch (StackOverflowError e) {
                throw err("INVALID_WKT", "input too deeply nested to parse");
            } catch (RuntimeException e) {
                throw err("INVALID_WKT", String.valueOf(e.getMessage()));
            }
        } else {
            if (geojson.length() > MAX_INPUT_CHARS) {
                throw err("INPUT_TOO_LARGE", "geojson is " + geojson.length() + " chars, exceeds cap of " + MAX_INPUT_CHARS);
            }
            try {
                parsed = new GeoJsonReader(FACTORY).read(geojson);
            } catch (ParseException e) {
                throw err("INVALID_GEOJSON", String.valueOf(e.getMessage()));
            } catch (StackOverflowError e) {
                throw err("INVALID_GEOJSON", "input too deeply nested to parse");
            } catch (RuntimeException e) {
                // json-simple / JTS's GeoJSON reader throw plain RuntimeException,
                // NumberFormatException, ClassCastException, or NullPointerException
                // on many malformed-JSON shapes rather than a checked ParseException.
                throw err("INVALID_GEOJSON", String.valueOf(e.getMessage()));
            }
        }

        if (parsed == null) {
            throw err(hasWkt ? "INVALID_WKT" : "INVALID_GEOJSON", "parser returned no geometry");
        }
        int n = parsed.getNumPoints();
        if (n > MAX_VERTICES) {
            throw err("TOO_MANY_VERTICES", "geometry has " + n + " vertices, exceeds cap of " + MAX_VERTICES);
        }
        for (Coordinate c : parsed.getCoordinates()) {
            if (!Double.isFinite(c.x) || !Double.isFinite(c.y)) {
                throw err("NON_FINITE_COORD", "geometry contains a NaN/Infinite coordinate");
            }
        }
        return parsed;
    }

    /** Encode a JTS geometry back into a successful Geometry envelope (both wkt and geojson set). */
    static Geometry build(org.locationtech.jts.geom.Geometry geom) {
        String wkt = new WKTWriter().write(geom);
        GeoJsonWriter gw = new GeoJsonWriter();
        gw.setEncodeCRS(false);
        String geojson = gw.write(geom);
        return Geometry.newBuilder().setWkt(wkt).setGeojson(geojson).build();
    }

    /** A failed Geometry envelope: error set, wkt/geojson left empty. */
    static Geometry errorGeometry(GeometryOpException e) {
        return Geometry.newBuilder().setError(toError(e)).build();
    }

    static GeometryError toError(GeometryOpException e) {
        return GeometryError.newBuilder().setCode(e.code).setMessage(String.valueOf(e.getMessage())).build();
    }

    static GeometryError toError(String code, String message) {
        return GeometryError.newBuilder().setCode(code).setMessage(message).build();
    }
}
