package zako.opt.entity;

import com.mojang.math.Axis;
import lombok.Generated;
import org.joml.Quaternionf;
import zako.opt.feature.Features;

public final class Turns {
    private static final Quaternionf TURN = new Quaternionf();

    public static Quaternionf degrees(Axis axis, float degrees) {
        if (!Features.FEWER_ALLOCATIONS.on) {
            return null;
        } else {
            float radians = degrees * (float) (Math.PI / 180.0);
            if (axis == Axis.YP) {
                return TURN.rotationY(radians);
            } else if (axis == Axis.XP) {
                return TURN.rotationX(radians);
            } else if (axis == Axis.ZP) {
                return TURN.rotationZ(radians);
            } else if (axis == Axis.YN) {
                return TURN.rotationY(-radians);
            } else if (axis == Axis.XN) {
                return TURN.rotationX(-radians);
            } else {
                return axis == Axis.ZN ? TURN.rotationZ(-radians) : null;
            }
        }
    }

    @Generated
    private Turns() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
