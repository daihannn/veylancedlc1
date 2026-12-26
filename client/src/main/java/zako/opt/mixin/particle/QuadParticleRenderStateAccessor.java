package zako.opt.mixin.particle;

import java.util.Map;
import net.minecraft.client.particle.SingleQuadParticle.Layer;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(QuadParticleRenderState.class)
public interface QuadParticleRenderStateAccessor {
    @Accessor("particles")
    Map<Layer, Object> zakoopt$particles();

    @Accessor("particleCount")
    int zakoopt$particleCount();

    @Accessor("particleCount")
    void zakoopt$setParticleCount(int i);
}
