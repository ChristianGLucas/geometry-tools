package nodes;

import axiom.AxiomContext;
import gen.Messages.Geometry;
import gen.Messages.ValidityResult;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.operation.valid.IsValidOp;
import org.locationtech.jts.operation.valid.TopologyValidationError;
import java.util.Map;

public class Validate {

    /**
     * Check whether a geometry is topologically valid per the OGC Simple
     * Features model (no self-intersections, correctly nested/ordered
     * holes, closed rings, etc.) and report why it is not, including the
     * offending coordinate's location where the validator can determine one.
     */
    public static ValidityResult validate(AxiomContext ax, Geometry input) {
        ax.log().info("validate handling", Map.of());
        try {
            org.locationtech.jts.geom.Geometry g = GeometryUtil.parse(input);
            IsValidOp op = new IsValidOp(g);
            TopologyValidationError err = op.getValidationError();
            if (err == null) {
                return ValidityResult.newBuilder().setValid(true).build();
            }
            Coordinate c = err.getCoordinate();
            ValidityResult.Builder b = ValidityResult.newBuilder()
                .setValid(false)
                .setReason(err.getMessage());
            if (c != null) {
                b.setHasLocation(true).setInvalidX(c.x).setInvalidY(c.y);
            }
            return b.build();
        } catch (GeometryUtil.GeometryOpException e) {
            return ValidityResult.newBuilder().setError(GeometryUtil.toError(e)).build();
        }
    }
}
