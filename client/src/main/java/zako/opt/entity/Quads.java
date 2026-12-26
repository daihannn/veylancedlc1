package zako.opt.entity;

import lombok.Generated;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;

public final class Quads {
    public static Direction direction(BakedQuad q) {
        return q.direction();
    }

    public static float z(BakedQuad q, int i) {
        return q.position(i).z();
    }

    @Generated
    private Quads() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
