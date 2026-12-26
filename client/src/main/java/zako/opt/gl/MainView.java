package zako.opt.gl;

import com.mojang.blaze3d.pipeline.RenderTarget;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

public final class MainView {
    public static RenderTarget target() {
        return Minecraft.getInstance().gameRenderer.mainRenderTarget();
    }

    public static Vec3 camera() {
        return Minecraft.getInstance().gameRenderer.mainCamera().position();
    }

    @Generated
    private MainView() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
