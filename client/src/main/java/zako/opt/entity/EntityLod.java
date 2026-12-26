package zako.opt.entity;

import lombok.Generated;
import zako.opt.feature.Features;

public final class EntityLod {
    public static boolean far(double distanceSq) {
        if (!Features.ENTITY_LOD.on) {
            return false;
        }

        double d = Features.ENTITY_LOD.distance;
        return distanceSq > d * d;
    }

    public static boolean farPlayer(double distanceSq) {
        double d = Features.PLAYER_LOD.distance;
        return Features.ENTITY_LOD.on && Features.PLAYER_LOD.on && distanceSq > d * d;
    }

    @Generated
    private EntityLod() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
