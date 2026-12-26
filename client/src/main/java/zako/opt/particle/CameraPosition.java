package zako.opt.particle;

import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class CameraPosition {
    public static Vec3 get() {
        return Minecraft.getInstance().gameRenderer.mainCamera().position();
    }

    @Generated
    private CameraPosition() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
