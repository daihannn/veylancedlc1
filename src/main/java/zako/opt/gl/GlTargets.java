package zako.opt.gl;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.backend.opengl.GlTexture;
import lombok.Generated;

public final class GlTargets {
    public static final boolean SAMPLERS = true;

    public static int depth(RenderTarget target) {
        GpuTexture depthTexture = target.getDepthTexture();
        int i;
        if (depthTexture instanceof GlTexture) {
            i = ((GlTexture)depthTexture).glId();
        } else {
            i = -1;
        }

        return i;
    }

    @Generated
    private GlTargets() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
