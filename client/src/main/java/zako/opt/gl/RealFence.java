package zako.opt.gl;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.GpuFence;
import lombok.Generated;

public final class RealFence {
    public static GpuFence create() {
        return RenderSystem.getDevice().createCommandEncoder().createFence();
    }

    @Generated
    private RealFence() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
